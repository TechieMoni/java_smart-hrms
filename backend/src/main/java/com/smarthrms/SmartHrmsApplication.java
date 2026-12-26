package com.smarthrms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartHrmsApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartHrmsApplication.class, args);
    }
}
