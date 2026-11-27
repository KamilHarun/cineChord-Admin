package com.example.cinechord;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
public class CineChordApplication {

    public static void main(String[] args) {
        SpringApplication.run(CineChordApplication.class, args);
    }

}
