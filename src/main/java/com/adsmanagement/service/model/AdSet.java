package com.adsmanagement.service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * AdSet entity representing a collection of ads for optimization
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "adsets")
public class AdSet {
    
    @Id
    private String id;
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotBlank(message = "Campaign ID is required")
    private String campaignId;
    
    @NotNull(message = "Target cost per result is required")
    @Positive(message = "Target cost per result must be positive")
    private BigDecimal targetCostPerResult;
    
    @NotNull(message = "Budget is required")
    @Positive(message = "Budget must be positive")
    private BigDecimal budget;
    
    @NotNull(message = "Current spend is required")
    private BigDecimal spend;
    
    @NotNull(message = "Results count is required")
    private Integer results;
    
    @NotNull(message = "Cost per result is required")
    private BigDecimal costPerResult;
    
    private String status; // ACTIVE, PAUSED, KILLED, OPTIMIZING
    
    private String optimizationStatus; // RUNNING, KILLED, SCALED, MAINTAINED
    
    private BigDecimal scaleFactor; // For budget scaling (e.g., 1.2 for 20% increase)
    
    private String bottleneckReason; // Reason for killing the ad set
    
    private LocalDateTime lastOptimizationRun;
    
    private Integer optimizationIterations;
    
    private List<String> adIds; // Associated ad IDs
    
    private String advertiserId;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    // Helper methods for optimization logic
    public boolean isSpendTooHigh() {
        return spend.compareTo(targetCostPerResult.multiply(BigDecimal.valueOf(2))) >= 0;
    }
    
    public boolean hasNoResults() {
        return results == null || results < 1;
    }
    
    public boolean isCostPerResultTooHigh() {
        return costPerResult.compareTo(targetCostPerResult.multiply(BigDecimal.valueOf(3))) > 0;
    }
    
    public boolean isSpendInLowRange() {
        return spend.compareTo(BigDecimal.valueOf(150)) >= 0 && spend.compareTo(BigDecimal.valueOf(500)) <= 0;
    }
    
    public boolean isSpendHigh() {
        return spend.compareTo(BigDecimal.valueOf(500)) > 0;
    }
    
    public boolean isQualified() {
        // This would be determined by business logic - for now, return true if we have results
        return results != null && results > 0;
    }
}
