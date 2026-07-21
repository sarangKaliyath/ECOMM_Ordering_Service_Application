package com.ecomm.ecomm_ordering_service_application.dto.response;

import com.ecomm.ecomm_ordering_service_application.model.OrderStatus;
import com.ecomm.ecomm_ordering_service_application.model.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class OrderSummaryResponse {
    private String orderNumber;
    private OrderStatus orderStatus;
    private PaymentStatus paymentStatus;
    private String paymentUrl;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal tax;
    private BigDecimal shippingCharge;
    private BigDecimal grandTotal;
    private String currency;
    private Date createdAt;
    private List<OrderItemResponse> orderItems;
}
