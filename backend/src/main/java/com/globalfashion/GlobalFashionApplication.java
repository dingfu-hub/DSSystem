package com.globalfashion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class GlobalFashionApplication {

    public static void main(String[] args) {
        SpringApplication.run(GlobalFashionApplication.class, args);
    }
}
