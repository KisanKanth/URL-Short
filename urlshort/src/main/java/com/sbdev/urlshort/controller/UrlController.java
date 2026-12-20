package com.sbdev.urlshort.controller;

import java.time.LocalDateTime;                             // NEW
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;                               // NEW
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;                                    // NEW
import org.springframework.web.bind.annotation.GetMapping;                                        // NEW
import org.springframework.web.bind.annotation.PathVariable;                                             // NEW
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.sbdev.urlshort.dto.LinkRes;
import com.sbdev.urlshort.dto.Req;
import com.sbdev.urlshort.dto.Res;
import com.sbdev.urlshort.model.Url;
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
        String code = svc.shorten(r.getUrl(), r.getDays());        // CHANGED: passes days
        return new Res(code, base + code);
    }

    // NEW: whole method
    @GetMapping("/api/links")
    public List<LinkRes> links() {
        List<LinkRes> out = new ArrayList<>();
        for (Url u : svc.all()) {
            out.add(new LinkRes(u.getCode(), base + u.getCode(), u.getLongUrl(),
                    u.getClicks(), u.getCreated(), u.getExpires()));
        }
        return out;
    }

    // CHANGED: whole method body
    @GetMapping("/{code}")
    public ResponseEntity<Void> go(@PathVariable String code) {
        Url u = svc.find(code);
        if (u == null) {
            return ResponseEntity.notFound().build();
        }
        if (u.getExpires() != null && u.getExpires().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.GONE).build();
        }
        svc.hit(code);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, u.getLongUrl())
                .build();
    }
}