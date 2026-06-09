package com.example.recycle.model;

public record Phone(
        Long id,
        String brand,
        String model,
        int releaseYear,
        String storage,
        String color,
        int basePrice,
        String description
) {
}
