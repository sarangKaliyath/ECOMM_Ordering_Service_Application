package com.ecomm.ecomm_ordering_service_application.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInitiateRequest {
    private Long amount;
    private String name;
    private String email;
    private String phoneNumber;
    private String orderId;
}
