package com.adsmanagement.service.service;

import com.adsmanagement.service.model.AdSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduled service for automatic ad set optimization
 * 
 * Runs optimization tasks at regular intervals
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdOptimizationScheduler {
    
    private final AdOptimizationService adOptimizationService;
    private final AdSetService adSetService;
    
    /**
     * Run optimization every hour for active ad sets
     * This is a fallback in case individual ad set optimization stops
     */
    @Scheduled(fixedRate = 3600000) // 1 hour in milliseconds
    public void runHourlyOptimization() {
        log.info("Running hourly optimization check at: {}", LocalDateTime.now());
        
        try {
            List<AdSet> activeAdSets = adSetService.getActiveAdSetsForOptimization();
            log.info("Found {} active ad sets for optimization", activeAdSets.size());
            
            for (AdSet adSet : activeAdSets) {
                // Check if ad set needs optimization (hasn't been optimized recently)
                if (shouldOptimizeAdSet(adSet)) {
                    log.info("Starting optimization for ad set: {}", adSet.getId());
                    adOptimizationService.optimizeAdSet(adSet.getId());
                }
            }
        } catch (Exception e) {
            log.error("Error during hourly optimization: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Run optimization every 6 hours for all active ad sets
     * This ensures all ad sets get regular optimization checks
     */
    @Scheduled(fixedRate = 21600000) // 6 hours in milliseconds
    public void runComprehensiveOptimization() {
        log.info("Running comprehensive optimization check at: {}", LocalDateTime.now());
        
        try {
            List<AdSet> activeAdSets = adSetService.getActiveAdSetsForOptimization();
            log.info("Running comprehensive optimization for {} active ad sets", activeAdSets.size());
            
            for (AdSet adSet : activeAdSets) {
                adOptimizationService.optimizeAdSet(adSet.getId());
            }
        } catch (Exception e) {
            log.error("Error during comprehensive optimization: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Clean up old killed ad sets daily
     */
    @Scheduled(cron = "0 0 2 * * ?") // Daily at 2 AM
    public void cleanupOldKilledAdSets() {
        log.info("Running cleanup of old killed ad sets at: {}", LocalDateTime.now());
        
        try {
            List<AdSet> killedAdSets = adSetService.getAdSetsByOptimizationStatus("KILLED");
            int cleanedCount = 0;
            
            for (AdSet adSet : killedAdSets) {
                // Delete ad sets that were killed more than 30 days ago
                if (adSet.getLastOptimizationRun() != null && 
                    adSet.getLastOptimizationRun().isBefore(LocalDateTime.now().minusDays(30))) {
                    adSetService.deleteAdSet(adSet.getId());
                    cleanedCount++;
                }
            }
            
            log.info("Cleaned up {} old killed ad sets", cleanedCount);
        } catch (Exception e) {
            log.error("Error during cleanup: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Check if ad set should be optimized
     */
    private boolean shouldOptimizeAdSet(AdSet adSet) {
        // Optimize if:
        // 1. Last optimization was more than 2 hours ago, OR
        // 2. Never been optimized, OR
        // 3. Has high spend or cost per result issues
        
        if (adSet.getLastOptimizationRun() == null) {
            return true; // Never been optimized
        }
        
        if (adSet.getLastOptimizationRun().isBefore(LocalDateTime.now().minusHours(2))) {
            return true; // Haven't been optimized in 2 hours
        }
        
        // Check for immediate optimization needs
        if (adSet.isSpendTooHigh() || adSet.isCostPerResultTooHigh()) {
            return true; // Needs immediate attention
        }
        
        return false;
    }
}
