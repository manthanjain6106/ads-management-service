package com.adsmanagement.service.service;

import com.adsmanagement.service.model.AdSet;
import com.adsmanagement.service.repository.AdSetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for AdSet optimization using agnostic algorithm
 * 
 * Implements the optimization procedure for managing ad sets based on performance metrics
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdOptimizationService {
    
    private final AdSetRepository adSetRepository;
    private final OptimizationHistoryService optimizationHistoryService;
    
    /**
     * Main optimization procedure as per the agnostic algorithm
     * 
     * @param adSetId The ID of the ad set to optimize
     */
    @Async
    public void optimizeAdSet(String adSetId) {
        log.info("Starting optimization for ad set: {}", adSetId);
        
        Optional<AdSet> adSetOpt = adSetRepository.findById(adSetId);
        if (adSetOpt.isEmpty()) {
            log.warn("Ad set not found: {}", adSetId);
            return;
        }
        
        AdSet adSet = adSetOpt.get();
        launch(adSet);
        
        // Main optimization loop
        while (isAdSetActive(adSet)) {
            try {
                // Check if ad set should be killed due to high spend with no results
                if (adSet.isSpendTooHigh() && adSet.hasNoResults()) {
                    log.info("Killing ad set {} - spend too high with no results", adSetId);
                    kill(adSet, "High spend with no results");
                    identifyBottleneckAndIterate(adSet);
                    return;
                }
                
                // Maintain budget
                maintainBudget(adSet);
                
                // Check if cost per result is too high
                if (adSet.isCostPerResultTooHigh()) {
                    log.info("Killing ad set {} - cost per result too high", adSetId);
                    kill(adSet, "Cost per result too high");
                    identifyBottleneckAndIterate(adSet);
                    return;
                }
                
                // Check qualification status
                if (!adSet.isQualified()) {
                    if (adSet.isSpendInLowRange()) {
                        // May be too little spend, check leads
                        log.info("Maintaining budget for ad set {} - low spend range", adSetId);
                        maintainBudget(adSet);
                    } else if (adSet.isSpendHigh()) {
                        log.info("Killing ad set {} - high spend without qualification", adSetId);
                        kill(adSet, "High spend without qualification");
                        identifyBottleneckAndIterate(adSet);
                        return;
                    }
                } else {
                    // We have qualified leads, conversations, or calls - scale budget
                    log.info("Scaling budget for ad set {} - qualified results", adSetId);
                    scaleBudget(adSet, 0.20); // 20% increase
                }
                
                // Update iteration count and last run time
                adSet.setOptimizationIterations(
                    (adSet.getOptimizationIterations() == null ? 0 : adSet.getOptimizationIterations()) + 1
                );
                adSet.setLastOptimizationRun(LocalDateTime.now());
                
                // Save the updated ad set
                adSetRepository.save(adSet);
                
                // Sleep for a period before next iteration (e.g., 1 hour)
                Thread.sleep(3600000); // 1 hour in milliseconds
                
            } catch (InterruptedException e) {
                log.warn("Optimization interrupted for ad set: {}", adSetId);
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("Error during optimization of ad set {}: {}", adSetId, e.getMessage(), e);
                break;
            }
        }
        
        log.info("Optimization completed for ad set: {}", adSetId);
    }
    
    /**
     * Launch the ad set (start it)
     */
    private void launch(AdSet adSet) {
        log.info("Launching ad set: {}", adSet.getId());
        AdSet previousState = createCopy(adSet);
        adSet.setStatus("ACTIVE");
        adSet.setOptimizationStatus("RUNNING");
        adSet.setLastOptimizationRun(LocalDateTime.now());
        adSetRepository.save(adSet);
        
        optimizationHistoryService.recordOptimizationAction(
            adSet, "LAUNCH", "Ad set launched for optimization", 
            previousState, "Ad set started optimization process"
        );
    }
    
    /**
     * Kill the ad set
     */
    @CacheEvict(value = "adsets", allEntries = true)
    private void kill(AdSet adSet, String reason) {
        log.info("Killing ad set: {} - Reason: {}", adSet.getId(), reason);
        AdSet previousState = createCopy(adSet);
        adSet.setStatus("KILLED");
        adSet.setOptimizationStatus("KILLED");
        adSet.setBottleneckReason(reason);
        adSet.setLastOptimizationRun(LocalDateTime.now());
        adSetRepository.save(adSet);
        
        optimizationHistoryService.recordOptimizationAction(
            adSet, "KILL", reason, 
            previousState, "Ad set killed due to: " + reason
        );
    }
    
    /**
     * Maintain the current budget
     */
    private void maintainBudget(AdSet adSet) {
        log.debug("Maintaining budget for ad set: {}", adSet.getId());
        AdSet previousState = createCopy(adSet);
        adSet.setOptimizationStatus("MAINTAINED");
        adSet.setLastOptimizationRun(LocalDateTime.now());
        adSetRepository.save(adSet);
        
        optimizationHistoryService.recordOptimizationAction(
            adSet, "MAINTAIN", "Budget maintained", 
            previousState, "Budget maintained at current level"
        );
    }
    
    /**
     * Scale the budget by the specified percentage
     */
    @CacheEvict(value = "adsets", allEntries = true)
    private void scaleBudget(AdSet adSet, double scalePercentage) {
        log.info("Scaling budget for ad set: {} by {}%", adSet.getId(), scalePercentage * 100);
        
        AdSet previousState = createCopy(adSet);
        BigDecimal currentBudget = adSet.getBudget();
        BigDecimal scaleFactor = BigDecimal.valueOf(1 + scalePercentage);
        BigDecimal newBudget = currentBudget.multiply(scaleFactor);
        
        adSet.setBudget(newBudget);
        adSet.setScaleFactor(scaleFactor);
        adSet.setOptimizationStatus("SCALED");
        adSet.setLastOptimizationRun(LocalDateTime.now());
        
        adSetRepository.save(adSet);
        
        optimizationHistoryService.recordOptimizationAction(
            adSet, "SCALE", "Budget scaled by " + (scalePercentage * 100) + "%", 
            previousState, "Budget scaled from " + currentBudget + " to " + newBudget
        );
        
        log.info("Budget scaled from {} to {} for ad set: {}", 
                currentBudget, newBudget, adSet.getId());
    }
    
    /**
     * Identify bottleneck and iterate (create new ad set or modify existing)
     */
    private void identifyBottleneckAndIterate(AdSet adSet) {
        log.info("Identifying bottleneck for ad set: {} - Reason: {}", 
                adSet.getId(), adSet.getBottleneckReason());
        
        // This is where you would implement logic to:
        // 1. Analyze the bottleneck reason
        // 2. Create a new ad set with different parameters
        // 3. Modify targeting, creative, or other aspects
        // 4. Log insights for future optimization
        
        // For now, we'll just log the bottleneck analysis
        logBottleneckAnalysis(adSet);
    }
    
    /**
     * Log bottleneck analysis for future reference
     */
    private void logBottleneckAnalysis(AdSet adSet) {
        log.info("Bottleneck Analysis for Ad Set {}: {}", 
                adSet.getId(), adSet.getBottleneckReason());
        log.info("Final Metrics - Spend: {}, Results: {}, Cost per Result: {}", 
                adSet.getSpend(), adSet.getResults(), adSet.getCostPerResult());
    }
    
    /**
     * Check if ad set is still active for optimization
     */
    private boolean isAdSetActive(AdSet adSet) {
        return "ACTIVE".equals(adSet.getStatus()) && 
               !"KILLED".equals(adSet.getOptimizationStatus());
    }
    
    /**
     * Get all ad sets that need optimization
     */
    public List<AdSet> getAdSetsForOptimization() {
        return adSetRepository.findActiveAdSetsForOptimization();
    }
    
    /**
     * Start optimization for all active ad sets
     */
    public void startOptimizationForAllAdSets() {
        List<AdSet> adSets = getAdSetsForOptimization();
        log.info("Starting optimization for {} ad sets", adSets.size());
        
        for (AdSet adSet : adSets) {
            optimizeAdSet(adSet.getId());
        }
    }
    
    /**
     * Update ad set metrics (spend, results, cost per result)
     */
    @CacheEvict(value = "adsets", allEntries = true)
    public void updateAdSetMetrics(String adSetId, BigDecimal spend, Integer results) {
        Optional<AdSet> adSetOpt = adSetRepository.findById(adSetId);
        if (adSetOpt.isPresent()) {
            AdSet adSet = adSetOpt.get();
            adSet.setSpend(spend);
            adSet.setResults(results);
            
            if (results > 0) {
                adSet.setCostPerResult(spend.divide(BigDecimal.valueOf(results), 2, BigDecimal.ROUND_HALF_UP));
            }
            
            adSetRepository.save(adSet);
            log.info("Updated metrics for ad set {}: spend={}, results={}, costPerResult={}", 
                    adSetId, spend, results, adSet.getCostPerResult());
        }
    }
    
    /**
     * Create a copy of the ad set for history tracking
     */
    private AdSet createCopy(AdSet original) {
        return AdSet.builder()
                .id(original.getId())
                .name(original.getName())
                .campaignId(original.getCampaignId())
                .targetCostPerResult(original.getTargetCostPerResult())
                .budget(original.getBudget())
                .spend(original.getSpend())
                .results(original.getResults())
                .costPerResult(original.getCostPerResult())
                .status(original.getStatus())
                .optimizationStatus(original.getOptimizationStatus())
                .scaleFactor(original.getScaleFactor())
                .bottleneckReason(original.getBottleneckReason())
                .lastOptimizationRun(original.getLastOptimizationRun())
                .optimizationIterations(original.getOptimizationIterations())
                .adIds(original.getAdIds())
                .advertiserId(original.getAdvertiserId())
                .createdAt(original.getCreatedAt())
                .updatedAt(original.getUpdatedAt())
                .build();
    }
}
