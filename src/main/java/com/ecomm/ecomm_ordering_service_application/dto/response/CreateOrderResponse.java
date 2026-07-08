package com.ecomm.ecomm_ordering_service_application.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrderResponse {
    private Long orderId;
    private String orderNumber;
    private String paymentUrl;
}
