public package com.sbdev.urlshort.repo;

import com.sbdev.urlshort.model.Url;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UrlRepo extends JpaRepository<Url, Long> {

    Url findByCode(String code);

    boolean existsByCode(String code);
} {
    
}
