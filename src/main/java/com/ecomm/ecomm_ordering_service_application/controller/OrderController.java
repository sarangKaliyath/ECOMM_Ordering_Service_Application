package com.ecomm.ecomm_ordering_service_application.controller;

import com.ecomm.ecomm_ordering_service_application.dto.request.CreateOrderRequest;
import com.ecomm.ecomm_ordering_service_application.dto.response.CreateOrderResponse;
import com.ecomm.ecomm_ordering_service_application.security.AuthenticatedUser;
import com.ecomm.ecomm_ordering_service_application.security.annotation.CurrentUser;
import com.ecomm.ecomm_ordering_service_application.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<CreateOrderResponse> createOrder(
            @CurrentUser AuthenticatedUser user,
            @RequestBody CreateOrderRequest createOrderRequest) {

        return ResponseEntity.ok(
                orderService.createOrder(user.getUserId(), user.getEmail(), createOrderRequest)
        );
    }

}
