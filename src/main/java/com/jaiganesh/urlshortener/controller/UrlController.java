package com.jaiganesh.urlshortener.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jaiganesh.urlshortener.dto.ShortenRequest;
import com.jaiganesh.urlshortener.dto.ShortenResponse;
import com.jaiganesh.urlshortener.dto.StatsResponse;
import com.jaiganesh.urlshortener.service.RateLimitService;
import com.jaiganesh.urlshortener.service.UrlService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class UrlController {

    private final UrlService urlService;
    private final RateLimitService rateLimitService;

    public UrlController(UrlService urlService, RateLimitService rateLimitService) {
        this.urlService = urlService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/shorten")
    public ResponseEntity<ShortenResponse> createShortUrl(
            @Valid @RequestBody ShortenRequest request,
            HttpServletRequest httpRequest) {

        rateLimitService.checkRateLimit(httpRequest.getRemoteAddr());

        ShortenResponse response = urlService.createShortUrl(request.getOriginalUrl());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    
    @GetMapping("/stats/{shortCode}")
    public ResponseEntity<StatsResponse> getStats(@PathVariable String shortCode){
    	
    	StatsResponse stats = urlService.getStats(shortCode);
    	return ResponseEntity.ok(stats);
    }
}