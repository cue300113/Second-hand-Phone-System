package com.example.recycle.model;

public record EvaluationResult(
        Long phoneId,
        int estimatedPrice,
        String pricingNote
) {
}
