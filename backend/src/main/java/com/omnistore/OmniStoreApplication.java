package com.omnistore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class OmniStoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(OmniStoreApplication.class, args);
    }
}
