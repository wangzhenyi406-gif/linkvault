package com.portfolio.linkvault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class LinkvaultApplication {
    public static void main(String[] args) {
        SpringApplication.run(LinkvaultApplication.class, args);
    }
}
