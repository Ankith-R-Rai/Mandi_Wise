package com.mandiwise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MandiWiseApplication {

    public static void main(String[] args) {
        SpringApplication.run(MandiWiseApplication.class, args);
    }
}
