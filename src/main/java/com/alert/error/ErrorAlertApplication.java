package com.alert.error;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ErrorAlertApplication {

    public static void main(String[] args) {
        SpringApplication.run(ErrorAlertApplication.class, args);
    }

}
