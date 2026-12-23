package com.sbdev.urlshort.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimit implements HandlerInterceptor {

    private static final int MAX = 10;
    private static final int WINDOW = 60;

    private final StringRedisTemplate redis;

    public RateLimit(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object h)
            throws Exception {

        // the browser's CORS preflight is not a real request, do not count it
        if (req.getMethod().equals("OPTIONS")) {
            return true;
        }

        String key = "rate:" + req.getRemoteAddr();
        Long n = null;
        try {
            n = redis.opsForValue().increment(key);
            if (n != null && n == 1) {
                redis.expire(key, Duration.ofSeconds(WINDOW));
            }
        } catch (Exception e) {
            return true;   // redis is down, let the request through
        }

        if (n != null && n > MAX) {
            res.setStatus(429);
            res.setHeader("Retry-After", String.valueOf(WINDOW));
            res.setContentType("application/json");
            res.getWriter().write("{\"error\":\"too many requests, try again in a minute\"}");
            return false;   // stop here, the controller never runs
        }
        return true;        // carry on to the controller
    }
}