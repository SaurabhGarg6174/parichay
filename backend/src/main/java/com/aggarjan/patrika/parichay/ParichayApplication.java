package com.aggarjan.patrika.parichay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ParichayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ParichayApplication.class, args);
    }
}
