package com.sbdev.urlshort.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final RateLimit rl;

    public WebConfig(RateLimit rl) {
        this.rl = rl;
    }

    @Override
    public void addInterceptors(InterceptorRegistry r) {
        r.addInterceptor(rl).addPathPatterns("/api/shorten");
    }
}