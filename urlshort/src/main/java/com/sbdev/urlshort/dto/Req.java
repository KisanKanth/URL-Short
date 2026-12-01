package com.sbdev.urlshort.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;    
import jakarta.validation.constraints.Size;       

public class Req {

    
    @NotBlank(message = "url is required")
    @Size(max = 2000, message = "url is too long")
    @Pattern(regexp = "^https?://.+", message = "url must start with http:// or https://")
    private String url;

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}