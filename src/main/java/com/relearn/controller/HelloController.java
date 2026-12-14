package com.relearn.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 第 0 周的"跑通验证"接口。
 * 目标：确认 JDK 21 + Spring Boot 4.1.2 + IDEA 已经能正常工作。
 *
 * 跑起来后访问：
 *   http://localhost:8080/api/hello
 *   http://localhost:8080/api/hello?name=张三
 */
@RestController
public class HelloController {

    @GetMapping("/api/hello")
    public Map<String, Object> hello(@RequestParam(defaultValue = "重新出发") String name) {
        return Map.of(
                "message", "你好，" + name + "！Java + AI 重启第 0 天。",
                "javaVersion", System.getProperty("java.version"),
                "now", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }
}
