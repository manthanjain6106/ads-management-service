package com.adsmanagement.service.controller;

import com.adsmanagement.service.model.Ad;
import com.adsmanagement.service.service.AdService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Ad management operations
 * 
 * Provides HTTP endpoints for CRUD operations on advertisements
 */
@RestController
@RequestMapping("/ads")
@RequiredArgsConstructor
public class AdController {
    
    private final AdService adService;
    
    /**
     * Get all ads
     */
    @GetMapping
    public ResponseEntity<List<Ad>> getAllAds() {
        List<Ad> ads = adService.getAllAds();
        return ResponseEntity.ok(ads);
    }
    
    /**
     * Get ad by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Ad> getAdById(@PathVariable String id) {
        return adService.getAdById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Create new ad
     */
    @PostMapping
    public ResponseEntity<Ad> createAd(@Valid @RequestBody Ad ad) {
        Ad createdAd = adService.createAd(ad);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAd);
    }
    
    /**
     * Update existing ad
     */
    @PutMapping("/{id}")
    public ResponseEntity<Ad> updateAd(@PathVariable String id, @Valid @RequestBody Ad ad) {
        return adService.updateAd(id, ad)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Delete ad
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAd(@PathVariable String id) {
        if (adService.deleteAd(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Get ads by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Ad>> getAdsByStatus(@PathVariable String status) {
        List<Ad> ads = adService.getAdsByStatus(status);
        return ResponseEntity.ok(ads);
    }
    
    /**
     * Get ads by category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Ad>> getAdsByCategory(@PathVariable String category) {
        List<Ad> ads = adService.getAdsByCategory(category);
        return ResponseEntity.ok(ads);
    }
    
    /**
     * Search ads by title
     */
    @GetMapping("/search")
    public ResponseEntity<List<Ad>> searchAdsByTitle(@RequestParam String title) {
        List<Ad> ads = adService.searchAdsByTitle(title);
        return ResponseEntity.ok(ads);
    }
}
