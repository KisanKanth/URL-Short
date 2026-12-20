package com.sbdev.urlshort.dto;

import java.time.LocalDateTime;

public class LinkRes {

    private String code;
    private String shortUrl;
    private String longUrl;
    private int clicks;
    private LocalDateTime created;
    private LocalDateTime expires;

    public LinkRes(String code, String shortUrl, String longUrl,
                   int clicks, LocalDateTime created, LocalDateTime expires) {
        this.code = code;
        this.shortUrl = shortUrl;
        this.longUrl = longUrl;
        this.clicks = clicks;
        this.created = created;
        this.expires = expires;
    }

    public String getCode() { return code; }
    public String getShortUrl() { return shortUrl; }
    public String getLongUrl() { return longUrl; }
    public int getClicks() { return clicks; }
    public LocalDateTime getCreated() { return created; }
    public LocalDateTime getExpires() { return expires; }
}