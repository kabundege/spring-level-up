package com.codewithmosh.store.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateItemToCartRequest {
    @NotNull(message="Quantity must be provided")
    @Min(value=1,message = "Must have at-least one")
    @Max(value = 100, message = "Must be lower than 100")
    private Integer quantity;
}
