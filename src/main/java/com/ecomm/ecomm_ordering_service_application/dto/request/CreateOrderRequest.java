package com.ecomm.ecomm_ordering_service_application.dto.request;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrderRequest {
    @Column(nullable = false)
    private Long shippingAddressId;


}
