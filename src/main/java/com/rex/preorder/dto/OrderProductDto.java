package com.rex.preorder.dto;

public record OrderProductDto(
    String slug,
    String title,
    long priceAmount,
    String currency
) {}
