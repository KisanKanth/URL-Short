package com.sbdev.urlshort.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.sbdev.urlshort.model.Url;
import com.sbdev.urlshort.repo.UrlRepo;
import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    UrlRepo repo;

    @Mock
    StringRedisTemplate redis;

    @Mock
    ValueOperations<String, String> ops;

    UrlService svc;

    @BeforeEach
    void setup() {
        lenient().when(redis.opsForValue()).thenReturn(ops);
        svc = new UrlService(repo, redis);
    }

    // helper: a link as it would come from the database
    private Url dbUrl() {
        Url u = new Url();
        u.setCode("abc");
        u.setLongUrl("https://google.com");
        return u;
    }

    // ---------- shorten ----------

    @Test
    void shortenReturnsSevenCharCode() {
        String code = svc.shorten("https://google.com", null);

        assertEquals(7, code.length());
        verify(repo, times(1)).save(any(Url.class));
    }

    @Test
    void shortenRetriesAfterCollision() {
        when(repo.save(any(Url.class)))
            .thenThrow(new DataIntegrityViolationException("duplicate"))
            .thenReturn(new Url());

        String code = svc.shorten("https://google.com", null);

        assertEquals(7, code.length());
        verify(repo, times(2)).save(any(Url.class));
    }

    @Test
    void shortenGivesUpAfterFiveCollisions() {
        when(repo.save(any(Url.class)))
            .thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThrows(RuntimeException.class,
            () -> svc.shorten("https://google.com", null));
        verify(repo, times(5)).save(any(Url.class));
    }

    // ---------- find ----------

    @Test
    void findUsesCacheWhenPresent() {
        when(ops.get("url:abc")).thenReturn("https://google.com");

        Url u = svc.find("abc");

        assertEquals("https://google.com", u.getLongUrl());
        verify(repo, never()).findByCode(anyString());
    }

    @Test
    void findOnMissReadsDatabaseAndCaches() {
        when(ops.get("url:abc")).thenReturn(null);
        when(repo.findByCode("abc")).thenReturn(dbUrl());

        Url u = svc.find("abc");

        assertEquals("https://google.com", u.getLongUrl());
        verify(ops).set("url:abc", "https://google.com", Duration.ofSeconds(3600));
    }

    @Test
    void findReturnsNullForUnknownCode() {
        when(ops.get("url:nope")).thenReturn(null);
        when(repo.findByCode("nope")).thenReturn(null);

        assertNull(svc.find("nope"));
        verify(ops, never()).set(anyString(), anyString(), any(Duration.class));
    }

    @Test
    void findDoesNotCacheExpiredLink() {
        Url u = dbUrl();
        u.setExpires(LocalDateTime.now().minusDays(1));
        when(ops.get("url:abc")).thenReturn(null);
        when(repo.findByCode("abc")).thenReturn(u);

        svc.find("abc");

        verify(ops, never()).set(anyString(), anyString(), any(Duration.class));
    }

    @Test
    void findCachesNoLongerThanTimeLeft() {
        Url u = dbUrl();
        u.setExpires(LocalDateTime.now().plusSeconds(120));
        when(ops.get("url:abc")).thenReturn(null);
        when(repo.findByCode("abc")).thenReturn(u);

        svc.find("abc");

        ArgumentCaptor<Duration> cap = ArgumentCaptor.forClass(Duration.class);
        verify(ops).set(eq("url:abc"), eq("https://google.com"), cap.capture());
        assertTrue(cap.getValue().getSeconds() <= 120);
    }

    @Test
    void findFallsBackToDatabaseWhenRedisIsDown() {
        when(ops.get("url:abc")).thenThrow(new RuntimeException("redis down"));
        when(repo.findByCode("abc")).thenReturn(dbUrl());

        Url u = svc.find("abc");

        assertEquals("https://google.com", u.getLongUrl());
    }
}