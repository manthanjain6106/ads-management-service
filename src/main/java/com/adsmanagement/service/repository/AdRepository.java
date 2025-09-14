package com.adsmanagement.service.repository;

import com.adsmanagement.service.model.Ad;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Ad entity
 * 
 * Provides data access methods for Ad operations with MongoDB
 */
@Repository
public interface AdRepository extends MongoRepository<Ad, String> {
    
    /**
     * Find ads by status with caching
     */
    @Cacheable(value = "ads", key = "#status")
    List<Ad> findByStatus(String status);
    
    /**
     * Find ads by category
     */
    List<Ad> findByCategory(String category);
    
    /**
     * Find ads by advertiser ID
     */
    List<Ad> findByAdvertiserId(String advertiserId);
    
    /**
     * Find active ads by category
     */
    @Query("{'status': 'ACTIVE', 'category': ?0}")
    List<Ad> findActiveAdsByCategory(String category);
    
    /**
     * Find ads by price range
     */
    @Query("{'price': {$gte: ?0, $lte: ?1}}")
    List<Ad> findByPriceRange(Double minPrice, Double maxPrice);
    
    /**
     * Find ads by title containing text (case insensitive)
     */
    @Query("{'title': {$regex: ?0, $options: 'i'}}")
    List<Ad> findByTitleContaining(String title);
}
