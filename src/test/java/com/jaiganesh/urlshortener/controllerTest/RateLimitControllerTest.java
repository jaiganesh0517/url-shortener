package com.jaiganesh.urlshortener.controllerTest;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.jaiganesh.urlshortener.controller.RedirectController;
import com.jaiganesh.urlshortener.controller.UrlController;
import com.jaiganesh.urlshortener.exception.GlobalExceptionHandler;
import com.jaiganesh.urlshortener.exception.RateLimitExceededException;
import com.jaiganesh.urlshortener.service.RateLimitService;
import com.jaiganesh.urlshortener.service.UrlService;

class RateLimitControllerTest {

    private UrlService urlService;
    private RateLimitService rateLimitService;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        urlService = mock(UrlService.class);
        rateLimitService = mock(RateLimitService.class);
        mvc = MockMvcBuilders
                .standaloneSetup(new UrlController(urlService, rateLimitService),
                        new RedirectController(urlService, rateLimitService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private void blockClient() {
        // MockMvc requests come from 127.0.0.1
        doThrow(new RateLimitExceededException("Rate limit exceeded"))
                .when(rateLimitService).checkRateLimit("127.0.0.1");
    }

    @Test
    void blockedShortenReturns429AndCreatesNothing() throws Exception {
        blockClient();
        mvc.perform(post("/api/v1/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"https://example.com\"}"))
                .andExpect(status().isTooManyRequests());
        verifyNoInteractions(urlService);
    }

    @Test
    void blockedRedirectIsNotCountedAsClick() throws Exception {
        blockClient();
        mvc.perform(get("/abc")).andExpect(status().isTooManyRequests());
        verifyNoInteractions(urlService);
    }

    @Test
    void allowedRedirectReturns302AndIgnoresForwardedHeader() throws Exception {
        when(urlService.getOriginalUrl("abc")).thenReturn("https://example.com");
        mvc.perform(get("/abc").header("X-Forwarded-For", "9.9.9.9"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com"));
        verify(rateLimitService).checkRateLimit("127.0.0.1");
    }
}