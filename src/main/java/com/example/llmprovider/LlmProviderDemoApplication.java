package com.example.llmprovider;

import com.example.llmprovider.config.LlmProviderProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(LlmProviderProperties.class)
public class LlmProviderDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(LlmProviderDemoApplication.class, args);
    }
}
