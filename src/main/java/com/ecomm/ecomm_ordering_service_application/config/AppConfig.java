package com.ecomm.ecomm_ordering_service_application.config;

import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;

@Configuration
public class AppConfig {

    @Value("${jwt.secret}")
    private String JwtSecret;

    @Bean
    public SecretKey secretKey() {
        return Keys.hmacShaKeyFor(JwtSecret.getBytes());
    }
}
