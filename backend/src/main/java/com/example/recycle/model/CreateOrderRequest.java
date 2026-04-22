package com.example.recycle.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
        @NotNull Long phoneId,
        @NotBlank String sellerName,
        @NotBlank String contact,
        @NotBlank String address,
        @NotBlank String appearance,
        int batteryHealth,
        boolean screenDamaged,
        boolean canBoot
) {
}
