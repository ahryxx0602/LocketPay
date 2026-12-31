package com.locketpay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.locketpay")
@EnableAsync
@EnableScheduling
public class LocketPayApplication {

    public static void main(String[] args) {
        SpringApplication.run(LocketPayApplication.class, args);
    }
}
