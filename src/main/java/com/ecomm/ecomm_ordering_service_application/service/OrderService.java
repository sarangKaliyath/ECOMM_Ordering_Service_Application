package com.ecomm.ecomm_ordering_service_application.service;

import com.ecomm.ecomm_ordering_service_application.dto.request.CreateOrderRequest;
import com.ecomm.ecomm_ordering_service_application.dto.response.CreateOrderResponse;

public interface OrderService {

    CreateOrderResponse createOrder(Long userId, String email, CreateOrderRequest createOrderRequest);

    void updatePaymentStatus(String orderNumber, String paymentId, String status);
}
