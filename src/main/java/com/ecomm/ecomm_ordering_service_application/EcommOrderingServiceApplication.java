package com.ecomm.ecomm_ordering_service_application;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class EcommOrderingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommOrderingServiceApplication.class, args);
    }

}
