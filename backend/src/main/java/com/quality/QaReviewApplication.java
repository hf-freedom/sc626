package com.quality;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class QaReviewApplication {

    public static void main(String[] args) {
        SpringApplication.run(QaReviewApplication.class, args);
    }
}
