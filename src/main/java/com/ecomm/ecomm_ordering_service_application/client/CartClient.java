package com.ecomm.ecomm_ordering_service_application.client;

import com.ecomm.ecomm_ordering_service_application.dto.response.CartResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "cart-service")
public interface CartClient {

    @GetMapping("/cart/get")
    CartResponse getCart();
}
