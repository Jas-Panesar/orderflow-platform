package com.jaskarn.orderflow.orders;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateOrderRequest(
    @NotBlank @Pattern(regexp = "[A-Z0-9][A-Z0-9_-]{1,39}") String sku,
    @Min(1) @Max(1000) int quantity
) {
}
