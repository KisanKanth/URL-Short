package com.sbdev.urlshort.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sbdev.urlshort.dto.Req;
import com.sbdev.urlshort.dto.Res;
import com.sbdev.urlshort.service.UrlService;

@RestController
@RequestMapping("/api")
public class UrlController {

    private final UrlService svc;
    private final String base;

    public UrlController(UrlService svc, @Value("${app.base}") String base) {
        this.svc = svc;
        this.base = base;
    }

    @PostMapping("/shorten")
    public Res shorten(@RequestBody Req r) {
        String code = svc.shorten(r.getUrl());
        return new Res(code, base + code);
    }
}