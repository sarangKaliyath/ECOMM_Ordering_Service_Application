package com.ecomm.ecomm_ordering_service_application.client;

import com.ecomm.ecomm_ordering_service_application.dto.request.PaymentInitiateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service")
public interface PaymentClient {

    @PostMapping("/payments/initiate")
    String initiatePayment(@RequestBody PaymentInitiateRequest request);
}
