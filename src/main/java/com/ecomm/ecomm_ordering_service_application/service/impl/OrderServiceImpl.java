package com.ecomm.ecomm_ordering_service_application.service.impl;

import com.ecomm.ecomm_ordering_service_application.client.CartClient;
import com.ecomm.ecomm_ordering_service_application.client.PaymentClient;
import com.ecomm.ecomm_ordering_service_application.client.ProfileClient;
import com.ecomm.ecomm_ordering_service_application.dto.request.CreateOrderRequest;
import com.ecomm.ecomm_ordering_service_application.dto.request.PaymentInitiateRequest;
import com.ecomm.ecomm_ordering_service_application.dto.request.PaymentStatusUpdateRequest;
import com.ecomm.ecomm_ordering_service_application.dto.response.CartResponse;
import com.ecomm.ecomm_ordering_service_application.dto.response.CreateOrderResponse;
import com.ecomm.ecomm_ordering_service_application.dto.response.ShippingAddressResponse;
import com.ecomm.ecomm_ordering_service_application.model.Order;
import com.ecomm.ecomm_ordering_service_application.model.OrderAddress;
import com.ecomm.ecomm_ordering_service_application.model.OrderItem;
import com.ecomm.ecomm_ordering_service_application.model.OrderStatus;
import com.ecomm.ecomm_ordering_service_application.model.PaymentStatus;
import com.ecomm.ecomm_ordering_service_application.model.Status;
import com.ecomm.ecomm_ordering_service_application.respository.OrderRepo;
import com.ecomm.ecomm_ordering_service_application.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final ProfileClient profileClient;
    private final CartClient cartClient;
    private final PaymentClient paymentClient;
    private final OrderRepo orderRepo;

    public CreateOrderResponse createOrder(Long userId, String email, CreateOrderRequest createOrderRequest) {

        ShippingAddressResponse shippingAddress =
                profileClient.getAddress(createOrderRequest.getShippingAddressId());

        OrderAddress orderAddress = OrderAddress.builder()
                .firstName(shippingAddress.getFirstName())
                .lastName(shippingAddress.getLastName())
                .phoneNumber(shippingAddress.getPhoneNumber())
                .addressLine1(shippingAddress.getAddressLine1())
                .addressLine2(shippingAddress.getAddressLine2())
                .city(shippingAddress.getCity())
                .state(shippingAddress.getState())
                .country(shippingAddress.getCountry())
                .pincode(shippingAddress.getPincode())
                .build();

        CartResponse cart = cartClient.getCart();
        if (cart == null || cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot create order: cart is empty");
        }

        Order order = new Order();
        order.setStatus(Status.ACTIVE);
        order.setOrderNumber(generateOrderNumber());
        order.setUserId(String.valueOf(userId));
        order.setShippingOrderAddress(orderAddress);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);

        List<OrderItem> orderItems = cart.getCartItems().stream()
                .map(cartItem -> {
                    BigDecimal unitPrice = BigDecimal.valueOf(cartItem.getPriceSnapshot());

                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrder(order);
                    orderItem.setProductId(cartItem.getProductId());
                    orderItem.setProductName(cartItem.getProductName());
                    orderItem.setProductImageUrl(cartItem.getImageUrl());
                    orderItem.setUnitPrice(unitPrice);
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.setTotalPrice(unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity())));
                    return orderItem;
                })
                .toList();

        BigDecimal subtotal = orderItems.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal shippingCharge = BigDecimal.ZERO;

        order.setOrderItems(orderItems);
        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setTax(tax);
        order.setShippingCharge(shippingCharge);
        order.setGrandTotal(subtotal.subtract(discount).add(tax).add(shippingCharge));
        order.setCurrency("INR");

        Order savedOrder = orderRepo.save(order);

        String paymentUrl = null;
        try {
            PaymentInitiateRequest paymentRequest = new PaymentInitiateRequest(
                    savedOrder.getGrandTotal().longValue(),
                    shippingAddress.getFirstName() + " " + shippingAddress.getLastName(),
                    email,
                    shippingAddress.getPhoneNumber(),
                    savedOrder.getOrderNumber()
            );
            paymentUrl = paymentClient.initiatePayment(paymentRequest);
        } catch (Exception e) {
            log.warn("Payment initiation failed for order {}", savedOrder.getOrderNumber(), e);
        }

        CreateOrderResponse response = new CreateOrderResponse();
        response.setOrderId(savedOrder.getId());
        response.setOrderNumber(savedOrder.getOrderNumber());
        response.setPaymentUrl(paymentUrl);

        return response;
    }

    public void updatePaymentStatus(String orderNumber, String paymentId, String status) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        order.setPaymentId(paymentId);

        if ("PAID".equalsIgnoreCase(status)) {
            order.setPaymentStatus(PaymentStatus.PAID);
            order.setOrderStatus(OrderStatus.CONFIRMED);
        } else {
            order.setPaymentStatus(PaymentStatus.FAILED);
        }

        orderRepo.save(order);
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
