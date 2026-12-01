package com.example.aishopbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class AiShopBotApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiShopBotApplication.class, args);
    }

}
