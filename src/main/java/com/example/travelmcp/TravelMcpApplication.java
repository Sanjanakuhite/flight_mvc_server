package com.example.travelmcp;

import com.example.travelmcp.config.RapidApiProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(RapidApiProperties.class)
public class TravelMcpApplication {
    public static void main(String[] args) {
        SpringApplication.run(TravelMcpApplication.class, args);
    }
}
