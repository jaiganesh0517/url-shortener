package com.jaiganesh.urlshortener.serviceTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import com.jaiganesh.urlshortener.config.AppProperties;
import com.jaiganesh.urlshortener.exception.RateLimitExceededException;
import com.jaiganesh.urlshortener.service.RateLimitService;

class RateLimitServiceTest {

    private static final String KEY = "rate_limit:ip:1.2.3.4";

    private RedisTemplate<String, String> redis;
    private ValueOperations<String, String> values;
    private RateLimitService service;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redis = mock(RedisTemplate.class);
        values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        service = new RateLimitService(redis, new AppProperties());
    }

    @Test
    void firstRequestStartsTheWindow() {
        when(values.increment(KEY)).thenReturn(1L);
        service.checkRateLimit("1.2.3.4");
        verify(redis).expire(KEY, Duration.ofSeconds(60));
    }

    @Test
    void allowsRequestAtTheLimit() {
        when(values.increment(KEY)).thenReturn(10L);
        assertDoesNotThrow(() -> service.checkRateLimit("1.2.3.4"));
    }

    @Test
    void rejectsRequestOverTheLimit() {
        when(values.increment(KEY)).thenReturn(11L);
        assertThrows(RateLimitExceededException.class, () -> service.checkRateLimit("1.2.3.4"));
    }
}