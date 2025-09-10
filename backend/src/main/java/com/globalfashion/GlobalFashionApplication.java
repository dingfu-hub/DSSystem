package com.globalfashion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class GlobalFashionApplication {
    public static void main(String[] args) {
        SpringApplication.run(GlobalFashionApplication.class, args);
    }
}

@RestController
class TestController {
    @GetMapping("/")
    public String home() {
        return "Global Fashion Store is running!";
    }
    
    @GetMapping("/api/health")
    public String health() {
        return "OK";
    }
}