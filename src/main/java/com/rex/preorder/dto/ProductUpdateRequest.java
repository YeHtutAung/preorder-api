package com.rex.preorder.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record ProductUpdateRequest(
    @Size(max = 200, message = "title max length is 200") String title,
    @Size(max = 2000, message = "description max length is 2000") String description,
    @Min(value = 0, message = "priceAmount must be >= 0") Long priceAmount,
    @Size(min = 3, max = 3, message = "currency must be 3 letters") String currency,
    Boolean active
) {}
