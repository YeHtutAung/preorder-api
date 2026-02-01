package com.rex.preorder.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrderCreateRequest(
    @NotBlank(message = "productSlug is required") @Size(max = 120, message = "productSlug max length is 120") String productSlug,
    @NotBlank(message = "customerName is required") @Size(max = 200, message = "customerName max length is 200") String customerName,
    @Email(message = "customerEmail must be a valid email") @Size(max = 320, message = "customerEmail max length is 320") String customerEmail,
    @Size(max = 40, message = "customerPhone max length is 40") String customerPhone
) {}
