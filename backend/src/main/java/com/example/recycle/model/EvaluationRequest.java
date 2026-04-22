package com.example.recycle.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EvaluationRequest(
        @NotNull Long phoneId,
        @NotBlank String appearance,
        @Min(0) @Max(100) int batteryHealth,
        boolean screenDamaged,
        boolean canBoot
) {
}
