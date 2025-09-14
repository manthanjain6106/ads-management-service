package com.adsmanagement.service.controller;

import com.adsmanagement.service.model.AdSet;
import com.adsmanagement.service.service.AdOptimizationService;
import com.adsmanagement.service.service.AdSetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST Controller for AdSet management operations
 * 
 * Provides HTTP endpoints for CRUD operations on ad sets and optimization
 */
@RestController
@RequestMapping("/adsets")
@RequiredArgsConstructor
public class AdSetController {
    
    private final AdSetService adSetService;
    private final AdOptimizationService adOptimizationService;
    
    /**
     * Get all ad sets
     */
    @GetMapping
    public ResponseEntity<List<AdSet>> getAllAdSets() {
        List<AdSet> adSets = adSetService.getAllAdSets();
        return ResponseEntity.ok(adSets);
    }
    
    /**
     * Get ad set by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<AdSet> getAdSetById(@PathVariable String id) {
        return adSetService.getAdSetById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Create new ad set
     */
    @PostMapping
    public ResponseEntity<AdSet> createAdSet(@Valid @RequestBody AdSet adSet) {
        AdSet createdAdSet = adSetService.createAdSet(adSet);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAdSet);
    }
    
    /**
     * Update existing ad set
     */
    @PutMapping("/{id}")
    public ResponseEntity<AdSet> updateAdSet(@PathVariable String id, @Valid @RequestBody AdSet adSet) {
        return adSetService.updateAdSet(id, adSet)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Delete ad set
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdSet(@PathVariable String id) {
        if (adSetService.deleteAdSet(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Get ad sets by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<AdSet>> getAdSetsByStatus(@PathVariable String status) {
        List<AdSet> adSets = adSetService.getAdSetsByStatus(status);
        return ResponseEntity.ok(adSets);
    }
    
    /**
     * Get ad sets by campaign ID
     */
    @GetMapping("/campaign/{campaignId}")
    public ResponseEntity<List<AdSet>> getAdSetsByCampaignId(@PathVariable String campaignId) {
        List<AdSet> adSets = adSetService.getAdSetsByCampaignId(campaignId);
        return ResponseEntity.ok(adSets);
    }
    
    /**
     * Get ad sets by advertiser ID
     */
    @GetMapping("/advertiser/{advertiserId}")
    public ResponseEntity<List<AdSet>> getAdSetsByAdvertiserId(@PathVariable String advertiserId) {
        List<AdSet> adSets = adSetService.getAdSetsByAdvertiserId(advertiserId);
        return ResponseEntity.ok(adSets);
    }
    
    /**
     * Get ad sets by optimization status
     */
    @GetMapping("/optimization-status/{optimizationStatus}")
    public ResponseEntity<List<AdSet>> getAdSetsByOptimizationStatus(@PathVariable String optimizationStatus) {
        List<AdSet> adSets = adSetService.getAdSetsByOptimizationStatus(optimizationStatus);
        return ResponseEntity.ok(adSets);
    }
    
    /**
     * Get active ad sets for optimization
     */
    @GetMapping("/active-for-optimization")
    public ResponseEntity<List<AdSet>> getActiveAdSetsForOptimization() {
        List<AdSet> adSets = adSetService.getActiveAdSetsForOptimization();
        return ResponseEntity.ok(adSets);
    }
    
    /**
     * Start optimization for a specific ad set
     */
    @PostMapping("/{id}/optimize")
    public ResponseEntity<String> startOptimization(@PathVariable String id) {
        adOptimizationService.optimizeAdSet(id);
        return ResponseEntity.ok("Optimization started for ad set: " + id);
    }
    
    /**
     * Start optimization for all active ad sets
     */
    @PostMapping("/optimize-all")
    public ResponseEntity<String> startOptimizationForAll() {
        adOptimizationService.startOptimizationForAllAdSets();
        return ResponseEntity.ok("Optimization started for all active ad sets");
    }
    
    /**
     * Update ad set metrics (spend, results, cost per result)
     */
    @PutMapping("/{id}/metrics")
    public ResponseEntity<String> updateAdSetMetrics(
            @PathVariable String id,
            @RequestParam BigDecimal spend,
            @RequestParam Integer results) {
        adOptimizationService.updateAdSetMetrics(id, spend, results);
        return ResponseEntity.ok("Metrics updated for ad set: " + id);
    }
    
    /**
     * Pause ad set
     */
    @PostMapping("/{id}/pause")
    public ResponseEntity<String> pauseAdSet(@PathVariable String id) {
        if (adSetService.pauseAdSet(id)) {
            return ResponseEntity.ok("Ad set paused: " + id);
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Resume ad set
     */
    @PostMapping("/{id}/resume")
    public ResponseEntity<String> resumeAdSet(@PathVariable String id) {
        if (adSetService.resumeAdSet(id)) {
            return ResponseEntity.ok("Ad set resumed: " + id);
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Get optimization statistics
     */
    @GetMapping("/optimization-stats")
    public ResponseEntity<OptimizationStats> getOptimizationStats() {
        List<AdSet> allAdSets = adSetService.getAllAdSets();
        
        long totalAdSets = allAdSets.size();
        long activeAdSets = allAdSets.stream()
                .filter(adSet -> "ACTIVE".equals(adSet.getStatus()))
                .count();
        long killedAdSets = allAdSets.stream()
                .filter(adSet -> "KILLED".equals(adSet.getOptimizationStatus()))
                .count();
        long scaledAdSets = allAdSets.stream()
                .filter(adSet -> "SCALED".equals(adSet.getOptimizationStatus()))
                .count();
        
        OptimizationStats stats = OptimizationStats.builder()
                .totalAdSets(totalAdSets)
                .activeAdSets(activeAdSets)
                .killedAdSets(killedAdSets)
                .scaledAdSets(scaledAdSets)
                .build();
        
        return ResponseEntity.ok(stats);
    }
    
    /**
     * Inner class for optimization statistics
     */
    @lombok.Data
    @lombok.Builder
    public static class OptimizationStats {
        private long totalAdSets;
        private long activeAdSets;
        private long killedAdSets;
        private long scaledAdSets;
    }
}
