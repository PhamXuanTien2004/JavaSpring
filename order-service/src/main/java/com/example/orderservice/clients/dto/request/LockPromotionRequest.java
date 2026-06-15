package com.example.orderservice.clients.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class LockPromotionRequest {
    @NotEmpty
    private String code;

    @NotNull
    private String usageLimit;
}
