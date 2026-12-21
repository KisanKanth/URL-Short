package com.sbdev.urlshort.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;                                    

import org.springframework.dao.DataIntegrityViolationException;                                             
import org.springframework.stereotype.Service;
import java.time.Duration;                                         
import org.springframework.data.redis.core.StringRedisTemplate;     

import com.sbdev.urlshort.model.Url;
import com.sbdev.urlshort.repo.UrlRepo;



@Service
public class UrlService {

    private static final String CH =
        "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private final UrlRepo repo;
    private final StringRedisTemplate redis;                        
    private final Random rnd = new SecureRandom();

    public UrlService(UrlRepo repo, StringRedisTemplate redis) {    
        this.repo = repo;
        this.redis = redis;                                        
    }

    private String gen() {
        String s = "";
        for (int i = 0; i < 7; i++) {
            s = s + CH.charAt(rnd.nextInt(CH.length()));
        }
        return s;
    }

    public String shorten(String longUrl, Integer days) {          // CHANGED: new parameter
        LocalDateTime exp = null;                                   // NEW
        if (days != null) {                                         // NEW
            exp = LocalDateTime.now().plusDays(days);               // NEW
        }                                                           // NEW
        for (int i = 0; i < 5; i++) {
            String code = gen();
            Url u = new Url();
            u.setCode(code);
            u.setLongUrl(longUrl);
            u.setExpires(exp);                                      // NEW
            try {
                repo.save(u);
                return code;
            } catch (DataIntegrityViolationException e) {
                // code already exists, loop and try a new one
            }
        }
        throw new RuntimeException("could not generate a unique code");
    }

    public Url find(String code) {
        String key = "url:" + code;

        String cached = null;
        try {
            cached = redis.opsForValue().get(key);
        } catch (Exception e) {
            // redis is down, fall through to the database
        }
        if (cached != null) {
            Url hit = new Url();
            hit.setCode(code);
            hit.setLongUrl(cached);
            return hit;
        }

        Url u = repo.findByCode(code);
        if (u == null) {
            return null;
        }

        long secs = 3600;
        if (u.getExpires() != null) {
            long left = Duration.between(LocalDateTime.now(), u.getExpires()).getSeconds();
            if (left <= 0) {
                return u;
            }
            if (left < secs) {
                secs = left;
            }
        }

        try {
            redis.opsForValue().set(key, u.getLongUrl(), Duration.ofSeconds(secs));
        } catch (Exception e) {
            // redis is down, ignore
        }
        return u;
    }

    public void hit(String code) {                                  // NEW
        repo.addClick(code);
    }

    public List<Url> all() {                                        // NEW
        return repo.findAllByOrderByCreatedDesc();
    }
}