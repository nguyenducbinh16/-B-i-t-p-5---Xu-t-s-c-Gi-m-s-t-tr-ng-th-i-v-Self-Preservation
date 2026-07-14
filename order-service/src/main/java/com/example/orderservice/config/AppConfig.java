package com.example.orderservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    // Cấu hình RestTemplate (cách truyền thống)
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    // Cấu hình RestClient (Spring Boot 3.2+)
    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }
}