package com.sbdev.urlshort.service;

import com.sbdev.urlshort.model.Url;
import com.sbdev.urlshort.repo.UrlRepo;
import java.security.SecureRandom;
import java.util.Random;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class UrlService {

    private static final String CH =
        "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private final UrlRepo repo;
    private final Random rnd = new SecureRandom();

    public UrlService(UrlRepo repo) {
        this.repo = repo;
    }

    private String gen() {
        String s = "";
        for (int i = 0; i < 7; i++) {
            s = s + CH.charAt(rnd.nextInt(CH.length()));
        }
        return s;
    }

    public String shorten(String longUrl) {
        for (int i = 0; i < 5; i++) {
            String code = gen();
            Url u = new Url();
            u.setCode(code);
            u.setLongUrl(longUrl);
            try {
                repo.save(u);
                return code;
            } catch (DataIntegrityViolationException e) {
                // code already exists, loop and try a new one
            }
        }
        throw new RuntimeException("could not generate a unique code");
    }

   
    public String find(String code) {
        Url u = repo.findByCode(code);
        if (u == null) return null;
        return u.getLongUrl();
    }
}