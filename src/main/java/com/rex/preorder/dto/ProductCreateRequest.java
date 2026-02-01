package com.rex.preorder.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductCreateRequest(
    @NotBlank(message = "slug is required") @Size(max = 120, message = "slug max length is 120") String slug,
    @NotBlank(message = "title is required") @Size(max = 200, message = "title max length is 200") String title,
    @NotBlank(message = "description is required") @Size(max = 2000, message = "description max length is 2000") String description,
    @Min(value = 0, message = "priceAmount must be >= 0") long priceAmount,
    @NotBlank(message = "currency is required") @Size(min = 3, max = 3, message = "currency must be 3 letters") String currency,
    @NotNull(message = "active is required") Boolean active
) {}
