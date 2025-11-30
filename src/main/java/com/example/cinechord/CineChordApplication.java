package com.example.cinechord;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
//@EnableConfigurationProperties(AdminProperties.class)
public class CineChordApplication {

    public static void main(String[] args) {
        SpringApplication.run(CineChordApplication.class, args);
    }

}
