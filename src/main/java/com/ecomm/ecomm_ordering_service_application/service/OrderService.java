package com.ecomm.ecomm_ordering_service_application.service;

import com.ecomm.ecomm_ordering_service_application.dto.request.CreateOrderRequest;
import com.ecomm.ecomm_ordering_service_application.dto.response.CreateOrderResponse;
import com.ecomm.ecomm_ordering_service_application.dto.response.OrderSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    CreateOrderResponse createOrder(Long userId, String email, CreateOrderRequest createOrderRequest);

    void updatePaymentStatus(String orderNumber, String paymentId, String status);

    Page<OrderSummaryResponse> getMyOrders(Long userId, Pageable pageable);

    Page<OrderSummaryResponse> getMyPendingOrders(Long userId, Pageable pageable);

    OrderSummaryResponse getOrderDetail(Long userId, String orderNumber);

    OrderSummaryResponse retryPayment(Long userId, String email, String orderNumber);
}
