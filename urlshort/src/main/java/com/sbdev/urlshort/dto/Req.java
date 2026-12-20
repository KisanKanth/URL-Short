package com.sbdev.urlshort.dto;

import jakarta.validation.constraints.Max;        // NEW
import jakarta.validation.constraints.Min;        // NEW
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class Req {

    @NotBlank(message = "url is required")
    @Size(max = 2000, message = "url is too long")
    @Pattern(regexp = "^https?://.+", message = "url must start with http:// or https://")
    private String url;

    // NEW: optional, null means never expires
    @Min(value = 1, message = "days must be at least 1")
    @Max(value = 365, message = "days must be at most 365")
    private Integer days;

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public Integer getDays() { return days; }                  // NEW
    public void setDays(Integer days) { this.days = days; }    // NEW
}