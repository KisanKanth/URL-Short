package com.sbdev.urlshort.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sbdev.urlshort.model.Url;

public interface UrlRepo extends JpaRepository<Url, Long> {

    Url findByCode(String code);

    boolean existsByCode(String code);
}