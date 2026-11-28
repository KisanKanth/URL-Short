package com.sbdev.urlshort;

import com.sbdev.urlshort.model.Url;
import com.sbdev.urlshort.repo.UrlRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    private final UrlRepo repo;

    public HelloController(UrlRepo repo) {
        this.repo = repo;
    }

    @GetMapping("/hello")
    public String hello() {
        return "it works";
    }

    @GetMapping("/test-save")
    public String save() {
        Url u = new Url();
        u.setCode("abc123");
        u.setLongUrl("https://example.com");
        repo.save(u);
        return "saved";
    }

    @GetMapping("/test-find")
    public String find() {
        Url u = repo.findByCode("abc123");
        if (u == null) return "not found";
        return u.getLongUrl();
    }
}