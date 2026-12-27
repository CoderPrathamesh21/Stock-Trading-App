package com.trading.orderservice.dto;

import com.trading.orderservice.entity.OrderType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequest {

    private String userId;

    @NotBlank(message = "symbol is required")
    private String symbol;

    @NotNull(message = "Order type is required - BUY OR SELL")
    private OrderType type;

    @Min(value = 1, message = "quantity must be at least 1")
    private int quantity;
}
