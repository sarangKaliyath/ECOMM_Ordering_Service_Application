package com.ecomm.ecomm_ordering_service_application.controller;

import com.ecomm.ecomm_ordering_service_application.dto.request.CreateOrderRequest;
import com.ecomm.ecomm_ordering_service_application.dto.response.CreateOrderResponse;
import com.ecomm.ecomm_ordering_service_application.dto.response.OrderSummaryResponse;
import com.ecomm.ecomm_ordering_service_application.security.AuthenticatedUser;
import com.ecomm.ecomm_ordering_service_application.security.annotation.CurrentUser;
import com.ecomm.ecomm_ordering_service_application.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    @GetMapping
    public ResponseEntity<Page<OrderSummaryResponse>> getMyOrders(
            @CurrentUser AuthenticatedUser user,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(orderService.getMyOrders(user.getUserId(), pageable));
    }

    @GetMapping("/pending")
    public ResponseEntity<Page<OrderSummaryResponse>> getMyPendingOrders(
            @CurrentUser AuthenticatedUser user,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(orderService.getMyPendingOrders(user.getUserId(), pageable));
    }

    @GetMapping("/{orderNumber}")
    public ResponseEntity<OrderSummaryResponse> getOrderDetail(
            @CurrentUser AuthenticatedUser user,
            @PathVariable String orderNumber) {

        return ResponseEntity.ok(orderService.getOrderDetail(user.getUserId(), orderNumber));
    }

    @PostMapping("/{orderNumber}/retry-payment")
    public ResponseEntity<OrderSummaryResponse> retryPayment(
            @CurrentUser AuthenticatedUser user,
            @PathVariable String orderNumber) {

        return ResponseEntity.ok(orderService.retryPayment(user.getUserId(), user.getEmail(), orderNumber));
    }

}
