package com.example.recycle.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateOrderRequest(
        @NotNull Long phoneId,
        @NotBlank String sellerName,
        @NotBlank @Pattern(regexp = "\\d{11}", message = "联系方式必须为11位数字") String contact,
        @NotBlank String address,
        @NotNull Double latitude,
        @NotNull Double longitude,
        @NotBlank String appearance,
        int batteryHealth,
        boolean screenDamaged,
        boolean canBoot
) {
}
