package com.adsmanagement.service.service;

import com.adsmanagement.service.model.AdSet;
import com.adsmanagement.service.model.OptimizationHistory;
import com.adsmanagement.service.repository.OptimizationHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for optimization history management
 * 
 * Handles tracking and retrieval of optimization events
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OptimizationHistoryService {
    
    private final OptimizationHistoryRepository optimizationHistoryRepository;
    
    /**
     * Record an optimization action
     */
    public void recordOptimizationAction(AdSet adSet, String action, String reason, 
                                       AdSet previousState, String details) {
        OptimizationHistory history = OptimizationHistory.builder()
                .adSetId(adSet.getId())
                .action(action)
                .reason(reason)
                .spendBefore(previousState != null ? previousState.getSpend() : null)
                .spendAfter(adSet.getSpend())
                .resultsBefore(previousState != null ? previousState.getResults() : null)
                .resultsAfter(adSet.getResults())
                .costPerResultBefore(previousState != null ? previousState.getCostPerResult() : null)
                .costPerResultAfter(adSet.getCostPerResult())
                .budgetBefore(previousState != null ? previousState.getBudget() : null)
                .budgetAfter(adSet.getBudget())
                .scaleFactor(adSet.getScaleFactor())
                .optimizationStatusBefore(previousState != null ? previousState.getOptimizationStatus() : null)
                .optimizationStatusAfter(adSet.getOptimizationStatus())
                .iterationNumber(adSet.getOptimizationIterations())
                .details(details)
                .build();
        
        optimizationHistoryRepository.save(history);
        log.info("Recorded optimization action: {} for ad set: {}", action, adSet.getId());
    }
    
    /**
     * Get optimization history for a specific ad set
     */
    public List<OptimizationHistory> getOptimizationHistory(String adSetId) {
        return optimizationHistoryRepository.findByAdSetIdOrderByTimestampDesc(adSetId);
    }
    
    /**
     * Get optimization history by action type
     */
    public List<OptimizationHistory> getOptimizationHistoryByAction(String action) {
        return optimizationHistoryRepository.findByActionOrderByTimestampDesc(action);
    }
    
    /**
     * Get recent optimization history
     */
    public List<OptimizationHistory> getRecentOptimizationHistory(int limit) {
        return optimizationHistoryRepository.findTop10ByOrderByTimestampDesc();
    }
    
    /**
     * Get optimization statistics
     */
    public OptimizationStats getOptimizationStats() {
        List<OptimizationHistory> allHistory = optimizationHistoryRepository.findAll();
        
        long totalActions = allHistory.size();
        long killActions = allHistory.stream()
                .filter(h -> "KILL".equals(h.getAction()))
                .count();
        long scaleActions = allHistory.stream()
                .filter(h -> "SCALE".equals(h.getAction()))
                .count();
        long maintainActions = allHistory.stream()
                .filter(h -> "MAINTAIN".equals(h.getAction()))
                .count();
        
        return OptimizationStats.builder()
                .totalActions(totalActions)
                .killActions(killActions)
                .scaleActions(scaleActions)
                .maintainActions(maintainActions)
                .build();
    }
    
    /**
     * Inner class for optimization statistics
     */
    @lombok.Data
    @lombok.Builder
    public static class OptimizationStats {
        private long totalActions;
        private long killActions;
        private long scaleActions;
        private long maintainActions;
    }
}
