package com.adsmanagement.service.service;

import com.adsmanagement.service.model.Ad;
import com.adsmanagement.service.repository.AdRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for Ad business logic
 * 
 * Handles business operations for advertisement management
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdService {
    
    private final AdRepository adRepository;
    
    /**
     * Get all ads
     */
    public List<Ad> getAllAds() {
        log.debug("Fetching all ads");
        return adRepository.findAll();
    }
    
    /**
     * Get ad by ID
     */
    @Cacheable(value = "ads", key = "#id")
    public Optional<Ad> getAdById(String id) {
        log.debug("Fetching ad with id: {}", id);
        return adRepository.findById(id);
    }
    
    /**
     * Create new ad
     */
    @CacheEvict(value = "ads", allEntries = true)
    public Ad createAd(Ad ad) {
        log.debug("Creating new ad: {}", ad.getTitle());
        ad.setStatus("ACTIVE");
        return adRepository.save(ad);
    }
    
    /**
     * Update existing ad
     */
    @CacheEvict(value = "ads", allEntries = true)
    public Optional<Ad> updateAd(String id, Ad ad) {
        log.debug("Updating ad with id: {}", id);
        return adRepository.findById(id)
                .map(existingAd -> {
                    existingAd.setTitle(ad.getTitle());
                    existingAd.setDescription(ad.getDescription());
                    existingAd.setPrice(ad.getPrice());
                    existingAd.setCategory(ad.getCategory());
                    existingAd.setImageUrl(ad.getImageUrl());
                    existingAd.setStatus(ad.getStatus());
                    existingAd.setAdvertiserId(ad.getAdvertiserId());
                    return adRepository.save(existingAd);
                });
    }
    
    /**
     * Delete ad
     */
    @CacheEvict(value = "ads", allEntries = true)
    public boolean deleteAd(String id) {
        log.debug("Deleting ad with id: {}", id);
        if (adRepository.existsById(id)) {
            adRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    /**
     * Get ads by status
     */
    @Cacheable(value = "ads", key = "#status")
    public List<Ad> getAdsByStatus(String status) {
        log.debug("Fetching ads with status: {}", status);
        return adRepository.findByStatus(status);
    }
    
    /**
     * Get ads by category
     */
    public List<Ad> getAdsByCategory(String category) {
        log.debug("Fetching ads with category: {}", category);
        return adRepository.findByCategory(category);
    }
    
    /**
     * Search ads by title
     */
    public List<Ad> searchAdsByTitle(String title) {
        log.debug("Searching ads with title containing: {}", title);
        return adRepository.findByTitleContaining(title);
    }
}
