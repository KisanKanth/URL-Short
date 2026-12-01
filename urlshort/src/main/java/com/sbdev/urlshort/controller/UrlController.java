package com.sbdev.urlshort.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.sbdev.urlshort.dto.Req;
import com.sbdev.urlshort.dto.Res;
import com.sbdev.urlshort.service.UrlService;

import jakarta.validation.Valid;

@RestController
public class UrlController {

    private final UrlService svc;
    private final String base;

    public UrlController(UrlService svc, @Value("${app.base}") String base) {
        this.svc = svc;
        this.base = base;
    }

    @PostMapping("/api/shorten")
    public Res shorten(@Valid @RequestBody Req r) {              
        String code = svc.shorten(r.getUrl());
        return new Res(code, base + code);
    }

    @GetMapping("/{code}")
    public ResponseEntity<Void> go(@PathVariable String code) {
        String longUrl = svc.find(code);
        if (longUrl == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, longUrl)
                .build();
    }
}