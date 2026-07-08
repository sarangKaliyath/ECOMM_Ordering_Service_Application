package com.ecomm.ecomm_ordering_service_application.service.impl;

import com.ecomm.ecomm_ordering_service_application.dto.request.CreateOrderRequest;
import com.ecomm.ecomm_ordering_service_application.dto.response.CreateOrderResponse;
import com.ecomm.ecomm_ordering_service_application.service.OrderService;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl implements OrderService {

    public CreateOrderResponse createOrder(Long userId, CreateOrderRequest createOrderRequest) {
        return null;
    }
}
