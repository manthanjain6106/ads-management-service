package com.adsmanagement.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for Ads Management Service
 * 
 * This microservice provides functionality for managing advertisements
 * with MongoDB for data persistence and Redis for caching.
 * 
 * @author Ads Management Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
@EnableMongoAuditing
@EnableAsync
@EnableScheduling
public class AdsManagementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdsManagementServiceApplication.class, args);
    }
}
