package com.codewithmosh.store.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class CartItemDto {
    private int quantity;
    private BigDecimal totalPrice;
    private CartProductDto product;
}
