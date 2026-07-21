package com.ecomm.ecomm_ordering_service_application.controller;

import com.ecomm.ecomm_ordering_service_application.dto.request.PaymentStatusUpdateRequest;
import com.ecomm.ecomm_ordering_service_application.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders/internal")
@RequiredArgsConstructor
public class InternalOrderController {

    private final OrderService orderService;

    @Value("${internal.api-key}")
    private String internalApiKey;

    @PostMapping("/{orderNumber}/payment-status")
    public ResponseEntity<Void> updatePaymentStatus(
            @RequestHeader("X-Internal-Api-Key") String apiKey,
            @PathVariable String orderNumber,
            @RequestBody PaymentStatusUpdateRequest request) {

        if (!internalApiKey.equals(apiKey)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        orderService.updatePaymentStatus(orderNumber, request.getPaymentId(), request.getStatus());
        return ResponseEntity.ok().build();
    }
}
