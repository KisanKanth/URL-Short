package com.sbdev.urlshort.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;                                              // NEW
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;          // NEW
import org.springframework.data.repository.query.Param;              // NEW
import org.springframework.transaction.annotation.Transactional;            // NEW

import com.sbdev.urlshort.model.Url;   // NEW

public interface UrlRepo extends JpaRepository<Url, Long> {

    Url findByCode(String code);

    boolean existsByCode(String code);

    List<Url> findAllByOrderByCreatedDesc();   // NEW: newest first

    // NEW: atomic increment done by the database
    @Modifying
    @Transactional
    @Query("update Url u set u.clicks = u.clicks + 1 where u.code = :code")
    void addClick(@Param("code") String code);
}