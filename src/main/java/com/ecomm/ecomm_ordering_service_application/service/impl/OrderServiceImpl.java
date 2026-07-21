package com.ecomm.ecomm_ordering_service_application.service.impl;

import com.ecomm.ecomm_ordering_service_application.client.CartClient;
import com.ecomm.ecomm_ordering_service_application.client.PaymentClient;
import com.ecomm.ecomm_ordering_service_application.client.ProfileClient;
import com.ecomm.ecomm_ordering_service_application.dto.request.CreateOrderRequest;
import com.ecomm.ecomm_ordering_service_application.dto.request.PaymentInitiateRequest;
import com.ecomm.ecomm_ordering_service_application.dto.request.PaymentStatusUpdateRequest;
import com.ecomm.ecomm_ordering_service_application.dto.response.CartResponse;
import com.ecomm.ecomm_ordering_service_application.dto.response.CreateOrderResponse;
import com.ecomm.ecomm_ordering_service_application.dto.response.OrderItemResponse;
import com.ecomm.ecomm_ordering_service_application.dto.response.OrderSummaryResponse;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
            savedOrder.setPaymentUrl(paymentUrl);
            orderRepo.save(savedOrder);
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

    public Page<OrderSummaryResponse> getMyOrders(Long userId, Pageable pageable) {
        return orderRepo.findByUserId(String.valueOf(userId), pageable).map(this::toSummary);
    }

    public Page<OrderSummaryResponse> getMyPendingOrders(Long userId, Pageable pageable) {
        return orderRepo.findByUserIdAndOrderStatus(String.valueOf(userId), OrderStatus.PENDING, pageable)
                .map(this::toSummary);
    }

    public OrderSummaryResponse getOrderDetail(Long userId, String orderNumber) {
        Order order = getOwnedOrder(userId, orderNumber);
        return toSummary(order);
    }

    public OrderSummaryResponse retryPayment(Long userId, String email, String orderNumber) {
        Order order = getOwnedOrder(userId, orderNumber);

        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending orders can retry payment");
        }

        OrderAddress shippingAddress = order.getShippingOrderAddress();
        PaymentInitiateRequest paymentRequest = new PaymentInitiateRequest(
                order.getGrandTotal().longValue(),
                shippingAddress.getFirstName() + " " + shippingAddress.getLastName(),
                email,
                shippingAddress.getPhoneNumber(),
                order.getOrderNumber()
        );

        String paymentUrl;
        try {
            paymentUrl = paymentClient.initiatePayment(paymentRequest);
        } catch (Exception e) {
            log.warn("Payment retry failed for order {}", order.getOrderNumber(), e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Failed to generate payment link, please try again later");
        }

        order.setPaymentUrl(paymentUrl);
        orderRepo.save(order);

        return toSummary(order);
    }

    private Order getOwnedOrder(Long userId, String orderNumber) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (!order.getUserId().equals(String.valueOf(userId))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }

        return order;
    }

    private OrderSummaryResponse toSummary(Order order) {
        OrderSummaryResponse response = new OrderSummaryResponse();
        response.setOrderNumber(order.getOrderNumber());
        response.setOrderStatus(order.getOrderStatus());
        response.setPaymentStatus(order.getPaymentStatus());
        response.setPaymentUrl(order.getPaymentUrl());
        response.setSubtotal(order.getSubtotal());
        response.setDiscount(order.getDiscount());
        response.setTax(order.getTax());
        response.setShippingCharge(order.getShippingCharge());
        response.setGrandTotal(order.getGrandTotal());
        response.setCurrency(order.getCurrency());
        response.setCreatedAt(order.getCreatedAt());
        response.setOrderItems(order.getOrderItems() == null ? List.of() :
                order.getOrderItems().stream().map(this::toItemResponse).toList());
        return response;
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        OrderItemResponse response = new OrderItemResponse();
        response.setProductId(item.getProductId());
        response.setProductName(item.getProductName());
        response.setProductImageUrl(item.getProductImageUrl());
        response.setUnitPrice(item.getUnitPrice());
        response.setQuantity(item.getQuantity());
        response.setTotalPrice(item.getTotalPrice());
        return response;
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
