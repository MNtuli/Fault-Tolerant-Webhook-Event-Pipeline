package com.system;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class WebhookPipelineApplication {
    public static void main(String[] args){
        SpringApplication.run(WebhookPipelineApplication.class, args);
    }
}
