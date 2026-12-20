package com.sbdev.urlshort.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Url {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false, length = 2000)
    private String longUrl;

    private LocalDateTime created = LocalDateTime.now();

    private int clicks = 0;

    private LocalDateTime expires;   // NEW: null means the link never expires

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLongUrl() { return longUrl; }
    public void setLongUrl(String longUrl) { this.longUrl = longUrl; }
    public LocalDateTime getCreated() { return created; }
    public int getClicks() { return clicks; }
    public void setClicks(int clicks) { this.clicks = clicks; }
    public LocalDateTime getExpires() { return expires; }                     // NEW
    public void setExpires(LocalDateTime expires) { this.expires = expires; } // NEW
}