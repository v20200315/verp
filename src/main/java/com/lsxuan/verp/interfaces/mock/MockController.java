package com.lsxuan.verp.interfaces.mock;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class MockController {

    @GetMapping("/mock/ping")
    public Map<String, Object> ping() {

        return Map.of("status", "ok", "timestamp", System.currentTimeMillis());
    }
}