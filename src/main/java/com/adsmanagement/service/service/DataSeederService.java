package com.adsmanagement.service.service;

import com.adsmanagement.service.model.Ad;
import com.adsmanagement.service.model.AdSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Service for seeding sample data
 * 
 * Creates sample ads and ad sets for testing the optimization algorithm
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DataSeederService implements CommandLineRunner {
    
    private final AdService adService;
    private final AdSetService adSetService;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("Starting data seeding...");
        
        // Create sample ads
        createSampleAds();
        
        // Create sample ad sets
        createSampleAdSets();
        
        log.info("Data seeding completed!");
    }
    
    private void createSampleAds() {
        log.info("Creating sample ads...");
        
        List<Ad> sampleAds = Arrays.asList(
            Ad.builder()
                .title("Summer Sale - 50% Off")
                .description("Get 50% off on all summer items")
                .price(new BigDecimal("99.99"))
                .category("Fashion")
                .imageUrl("https://example.com/summer-sale.jpg")
                .status("ACTIVE")
                .advertiserId("advertiser-1")
                .build(),
                
            Ad.builder()
                .title("Tech Gadgets - Latest Collection")
                .description("Discover the latest tech gadgets")
                .price(new BigDecimal("299.99"))
                .category("Electronics")
                .imageUrl("https://example.com/tech-gadgets.jpg")
                .status("ACTIVE")
                .advertiserId("advertiser-1")
                .build(),
                
            Ad.builder()
                .title("Home Decor - Modern Living")
                .description("Transform your home with modern decor")
                .price(new BigDecimal("149.99"))
                .category("Home & Garden")
                .imageUrl("https://example.com/home-decor.jpg")
                .status("ACTIVE")
                .advertiserId("advertiser-2")
                .build(),
                
            Ad.builder()
                .title("Fitness Equipment - Stay Fit")
                .description("Professional fitness equipment for home")
                .price(new BigDecimal("199.99"))
                .category("Sports")
                .imageUrl("https://example.com/fitness.jpg")
                .status("ACTIVE")
                .advertiserId("advertiser-2")
                .build(),
                
            Ad.builder()
                .title("Books - Best Sellers")
                .description("Collection of best-selling books")
                .price(new BigDecimal("24.99"))
                .category("Books")
                .imageUrl("https://example.com/books.jpg")
                .status("ACTIVE")
                .advertiserId("advertiser-3")
                .build()
        );
        
        for (Ad ad : sampleAds) {
            try {
                adService.createAd(ad);
                log.info("Created sample ad: {}", ad.getTitle());
            } catch (Exception e) {
                log.warn("Failed to create sample ad: {} - {}", ad.getTitle(), e.getMessage());
            }
        }
    }
    
    private void createSampleAdSets() {
        log.info("Creating sample ad sets...");
        
        List<AdSet> sampleAdSets = Arrays.asList(
            AdSet.builder()
                .name("Summer Campaign - High Performance")
                .campaignId("campaign-1")
                .targetCostPerResult(new BigDecimal("50.00"))
                .budget(new BigDecimal("1000.00"))
                .spend(new BigDecimal("150.00"))
                .results(3)
                .costPerResult(new BigDecimal("50.00"))
                .status("ACTIVE")
                .optimizationStatus("RUNNING")
                .optimizationIterations(0)
                .adIds(Arrays.asList("ad-1", "ad-2"))
                .advertiserId("advertiser-1")
                .build(),
                
            AdSet.builder()
                .name("Tech Campaign - Testing Phase")
                .campaignId("campaign-2")
                .targetCostPerResult(new BigDecimal("75.00"))
                .budget(new BigDecimal("500.00"))
                .spend(new BigDecimal("400.00"))
                .results(0)
                .costPerResult(new BigDecimal("0.00"))
                .status("ACTIVE")
                .optimizationStatus("RUNNING")
                .optimizationIterations(0)
                .adIds(Arrays.asList("ad-3"))
                .advertiserId("advertiser-2")
                .build(),
                
            AdSet.builder()
                .name("Home Decor - Scaling Phase")
                .campaignId("campaign-3")
                .targetCostPerResult(new BigDecimal("30.00"))
                .budget(new BigDecimal("2000.00"))
                .spend(new BigDecimal("600.00"))
                .results(20)
                .costPerResult(new BigDecimal("30.00"))
                .status("ACTIVE")
                .optimizationStatus("RUNNING")
                .optimizationIterations(0)
                .adIds(Arrays.asList("ad-4"))
                .advertiserId("advertiser-2")
                .build(),
                
            AdSet.builder()
                .name("Books - Low Budget Test")
                .campaignId("campaign-4")
                .targetCostPerResult(new BigDecimal("15.00"))
                .budget(new BigDecimal("200.00"))
                .spend(new BigDecimal("180.00"))
                .results(2)
                .costPerResult(new BigDecimal("90.00"))
                .status("ACTIVE")
                .optimizationStatus("RUNNING")
                .optimizationIterations(0)
                .adIds(Arrays.asList("ad-5"))
                .advertiserId("advertiser-3")
                .build()
        );
        
        for (AdSet adSet : sampleAdSets) {
            try {
                adSetService.createAdSet(adSet);
                log.info("Created sample ad set: {}", adSet.getName());
            } catch (Exception e) {
                log.warn("Failed to create sample ad set: {} - {}", adSet.getName(), e.getMessage());
            }
        }
    }
}
