package com.ecomm.ecomm_ordering_service_application.client;

import com.ecomm.ecomm_ordering_service_application.dto.response.ShippingAddressResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "profile-service")
public interface ProfileClient {

    @GetMapping("/profile/me/addresses/{addressId}")
    ShippingAddressResponse getAddress(
            @PathVariable Long addressId);
}
