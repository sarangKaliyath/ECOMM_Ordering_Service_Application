package com.ecomm.ecomm_ordering_service_application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {
    private List<CartItemResponse> cartItems;
    private Double totalPrice;
    private Integer totalQuantity;
}
