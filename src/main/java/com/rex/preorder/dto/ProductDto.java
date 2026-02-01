package com.rex.preorder.dto;

import java.util.UUID;

public record ProductDto(
    UUID id,
    String slug,
    String title,
    String description,
    long priceAmount,
    String currency
) {}
