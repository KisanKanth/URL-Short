package com.sbdev.urlshort.dto;

public class Res {

    private String code;
    private String shortUrl;

    public Res(String code, String shortUrl) {
        this.code = code;
        this.shortUrl = shortUrl;
    }

    public String getCode() { return code; }
    public String getShortUrl() { return shortUrl; }
}