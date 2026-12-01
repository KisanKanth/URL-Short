package com.sbdev.urlshort.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ErrHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> bad(MethodArgumentNotValidException e) {
        String msg = "";
        for (FieldError f : e.getBindingResult().getFieldErrors()) {
            if (!msg.equals("")) msg = msg + "; ";
            msg = msg + f.getDefaultMessage();
        }
        Map<String, String> m = new HashMap<>();
        m.put("error", msg);
        return ResponseEntity.badRequest().body(m);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> unread(HttpMessageNotReadableException e) {
        Map<String, String> m = new HashMap<>();
        m.put("error", "request body is missing or not valid JSON");
        return ResponseEntity.badRequest().body(m);
    }
}