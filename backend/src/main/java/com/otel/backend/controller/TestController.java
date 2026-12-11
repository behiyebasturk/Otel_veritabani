package com.otel.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TestController {

    @GetMapping("/api/yonetici/test")
    public Map<String, String> yoneticiTest() {
        return Map.of("mesaj", "Yonetici alani");
    }

    @GetMapping("/api/misafir/test")
    public Map<String, String> misafirTest() {
        return Map.of("mesaj", "Misafir alani");
    }
}