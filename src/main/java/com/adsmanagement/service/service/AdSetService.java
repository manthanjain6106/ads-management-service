package com.adsmanagement.service.service;

import com.adsmanagement.service.model.AdSet;
import com.adsmanagement.service.repository.AdSetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for AdSet business logic
 * 
 * Handles business operations for ad set management
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdSetService {
    
    private final AdSetRepository adSetRepository;
    
    /**
     * Get all ad sets
     */
    public List<AdSet> getAllAdSets() {
        log.debug("Fetching all ad sets");
        return adSetRepository.findAll();
    }
    
    /**
     * Get ad set by ID
     */
    @Cacheable(value = "adsets", key = "#id")
    public Optional<AdSet> getAdSetById(String id) {
        log.debug("Fetching ad set with id: {}", id);
        return adSetRepository.findById(id);
    }
    
    /**
     * Create new ad set
     */
    @CacheEvict(value = "adsets", allEntries = true)
    public AdSet createAdSet(AdSet adSet) {
        log.debug("Creating new ad set: {}", adSet.getName());
        adSet.setStatus("ACTIVE");
        adSet.setOptimizationStatus("RUNNING");
        adSet.setOptimizationIterations(0);
        return adSetRepository.save(adSet);
    }
    
    /**
     * Update existing ad set
     */
    @CacheEvict(value = "adsets", allEntries = true)
    public Optional<AdSet> updateAdSet(String id, AdSet adSet) {
        log.debug("Updating ad set with id: {}", id);
        return adSetRepository.findById(id)
                .map(existingAdSet -> {
                    existingAdSet.setName(adSet.getName());
                    existingAdSet.setCampaignId(adSet.getCampaignId());
                    existingAdSet.setTargetCostPerResult(adSet.getTargetCostPerResult());
                    existingAdSet.setBudget(adSet.getBudget());
                    existingAdSet.setSpend(adSet.getSpend());
                    existingAdSet.setResults(adSet.getResults());
                    existingAdSet.setCostPerResult(adSet.getCostPerResult());
                    existingAdSet.setStatus(adSet.getStatus());
                    existingAdSet.setAdIds(adSet.getAdIds());
                    existingAdSet.setAdvertiserId(adSet.getAdvertiserId());
                    return adSetRepository.save(existingAdSet);
                });
    }
    
    /**
     * Delete ad set
     */
    @CacheEvict(value = "adsets", allEntries = true)
    public boolean deleteAdSet(String id) {
        log.debug("Deleting ad set with id: {}", id);
        if (adSetRepository.existsById(id)) {
            adSetRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    /**
     * Get ad sets by status
     */
    @Cacheable(value = "adsets", key = "#status")
    public List<AdSet> getAdSetsByStatus(String status) {
        log.debug("Fetching ad sets with status: {}", status);
        return adSetRepository.findByStatus(status);
    }
    
    /**
     * Get ad sets by campaign ID
     */
    public List<AdSet> getAdSetsByCampaignId(String campaignId) {
        log.debug("Fetching ad sets with campaign ID: {}", campaignId);
        return adSetRepository.findByCampaignId(campaignId);
    }
    
    /**
     * Get ad sets by advertiser ID
     */
    public List<AdSet> getAdSetsByAdvertiserId(String advertiserId) {
        log.debug("Fetching ad sets with advertiser ID: {}", advertiserId);
        return adSetRepository.findByAdvertiserId(advertiserId);
    }
    
    /**
     * Get ad sets by optimization status
     */
    public List<AdSet> getAdSetsByOptimizationStatus(String optimizationStatus) {
        log.debug("Fetching ad sets with optimization status: {}", optimizationStatus);
        return adSetRepository.findByOptimizationStatus(optimizationStatus);
    }
    
    /**
     * Get active ad sets for optimization
     */
    public List<AdSet> getActiveAdSetsForOptimization() {
        log.debug("Fetching active ad sets for optimization");
        return adSetRepository.findActiveAdSetsForOptimization();
    }
    
    /**
     * Pause ad set
     */
    @CacheEvict(value = "adsets", allEntries = true)
    public boolean pauseAdSet(String id) {
        log.debug("Pausing ad set with id: {}", id);
        return adSetRepository.findById(id)
                .map(adSet -> {
                    adSet.setStatus("PAUSED");
                    adSet.setOptimizationStatus("PAUSED");
                    adSetRepository.save(adSet);
                    return true;
                })
                .orElse(false);
    }
    
    /**
     * Resume ad set
     */
    @CacheEvict(value = "adsets", allEntries = true)
    public boolean resumeAdSet(String id) {
        log.debug("Resuming ad set with id: {}", id);
        return adSetRepository.findById(id)
                .map(adSet -> {
                    adSet.setStatus("ACTIVE");
                    adSet.setOptimizationStatus("RUNNING");
                    adSetRepository.save(adSet);
                    return true;
                })
                .orElse(false);
    }
}
