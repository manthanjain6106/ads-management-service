package com.adsmanagement.service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Optimization history entity for tracking ad set optimization events
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "optimization_history")
public class OptimizationHistory {
    
    @Id
    private String id;
    
    private String adSetId;
    
    private String action; // LAUNCH, KILL, SCALE, MAINTAIN, PAUSE, RESUME
    
    private String reason; // Reason for the action
    
    private BigDecimal spendBefore;
    private BigDecimal spendAfter;
    
    private Integer resultsBefore;
    private Integer resultsAfter;
    
    private BigDecimal costPerResultBefore;
    private BigDecimal costPerResultAfter;
    
    private BigDecimal budgetBefore;
    private BigDecimal budgetAfter;
    
    private BigDecimal scaleFactor; // For scaling actions
    
    private String optimizationStatusBefore;
    private String optimizationStatusAfter;
    
    private Integer iterationNumber;
    
    @CreatedDate
    private LocalDateTime timestamp;
    
    private String details; // Additional details about the optimization
}
