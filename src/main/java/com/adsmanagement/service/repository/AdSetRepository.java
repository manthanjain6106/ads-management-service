package com.adsmanagement.service.repository;

import com.adsmanagement.service.model.AdSet;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for AdSet entity
 * 
 * Provides data access methods for AdSet operations with MongoDB
 */
@Repository
public interface AdSetRepository extends MongoRepository<AdSet, String> {
    
    /**
     * Find ad sets by status with caching
     */
    @Cacheable(value = "adsets", key = "#status")
    List<AdSet> findByStatus(String status);
    
    /**
     * Find ad sets by campaign ID
     */
    List<AdSet> findByCampaignId(String campaignId);
    
    /**
     * Find ad sets by advertiser ID
     */
    List<AdSet> findByAdvertiserId(String advertiserId);
    
    /**
     * Find active ad sets for optimization
     */
    @Query("{'status': 'ACTIVE', 'optimizationStatus': {$in: ['RUNNING', null]}}")
    List<AdSet> findActiveAdSetsForOptimization();
    
    /**
     * Find ad sets by optimization status
     */
    List<AdSet> findByOptimizationStatus(String optimizationStatus);
    
    /**
     * Find ad sets that need optimization (spend conditions)
     */
    @Query("{'status': 'ACTIVE', 'spend': {$gte: ?0, $lte: ?1}}")
    List<AdSet> findAdSetsBySpendRange(Double minSpend, Double maxSpend);
    
    /**
     * Find ad sets by cost per result threshold
     */
    @Query("{'costPerResult': {$gt: ?0}}")
    List<AdSet> findAdSetsByCostPerResultThreshold(Double threshold);
}
