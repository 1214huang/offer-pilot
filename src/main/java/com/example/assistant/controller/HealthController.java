package com.example.assistant.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 健康检查接口。
 * 用来确认后端是否启动成功，不参与业务。
 */
@RestController
public class HealthController {

    /** 根路径：给人看的服务信息，避免直接访问 / 时看到 500 */
    @GetMapping("/")
    public Map<String, String> root() {
        return Map.of(
                "service", "OfferPilot API",
                "status", "ok",
                "health", "/api/health"
        );
    }

    /** 浏览器访问 /api/health，返回 {"status":"ok"} 就说明服务正常 */
    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
