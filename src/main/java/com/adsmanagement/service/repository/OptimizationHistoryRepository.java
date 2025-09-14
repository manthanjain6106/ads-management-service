package com.adsmanagement.service.repository;

import com.adsmanagement.service.model.OptimizationHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for OptimizationHistory entity
 * 
 * Provides data access methods for optimization history operations
 */
@Repository
public interface OptimizationHistoryRepository extends MongoRepository<OptimizationHistory, String> {
    
    /**
     * Find optimization history by ad set ID, ordered by timestamp descending
     */
    List<OptimizationHistory> findByAdSetIdOrderByTimestampDesc(String adSetId);
    
    /**
     * Find optimization history by action, ordered by timestamp descending
     */
    List<OptimizationHistory> findByActionOrderByTimestampDesc(String action);
    
    /**
     * Find top 10 most recent optimization history entries
     */
    List<OptimizationHistory> findTop10ByOrderByTimestampDesc();
}
