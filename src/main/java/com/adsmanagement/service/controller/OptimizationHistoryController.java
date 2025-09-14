package com.adsmanagement.service.controller;

import com.adsmanagement.service.model.OptimizationHistory;
import com.adsmanagement.service.service.OptimizationHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for optimization history operations
 * 
 * Provides HTTP endpoints for viewing optimization history and statistics
 */
@RestController
@RequestMapping("/optimization-history")
@RequiredArgsConstructor
public class OptimizationHistoryController {
    
    private final OptimizationHistoryService optimizationHistoryService;
    
    /**
     * Get optimization history for a specific ad set
     */
    @GetMapping("/adset/{adSetId}")
    public ResponseEntity<List<OptimizationHistory>> getOptimizationHistoryByAdSet(@PathVariable String adSetId) {
        List<OptimizationHistory> history = optimizationHistoryService.getOptimizationHistory(adSetId);
        return ResponseEntity.ok(history);
    }
    
    /**
     * Get optimization history by action type
     */
    @GetMapping("/action/{action}")
    public ResponseEntity<List<OptimizationHistory>> getOptimizationHistoryByAction(@PathVariable String action) {
        List<OptimizationHistory> history = optimizationHistoryService.getOptimizationHistoryByAction(action);
        return ResponseEntity.ok(history);
    }
    
    /**
     * Get recent optimization history
     */
    @GetMapping("/recent")
    public ResponseEntity<List<OptimizationHistory>> getRecentOptimizationHistory(
            @RequestParam(defaultValue = "10") int limit) {
        List<OptimizationHistory> history = optimizationHistoryService.getRecentOptimizationHistory(limit);
        return ResponseEntity.ok(history);
    }
    
    /**
     * Get optimization statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<OptimizationHistoryService.OptimizationStats> getOptimizationStats() {
        OptimizationHistoryService.OptimizationStats stats = optimizationHistoryService.getOptimizationStats();
        return ResponseEntity.ok(stats);
    }
}
