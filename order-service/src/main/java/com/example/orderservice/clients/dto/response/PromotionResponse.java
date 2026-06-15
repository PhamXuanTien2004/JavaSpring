package com.example.orderservice.clients.dto.response;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PromotionResponse {

    private String name;

    private String code;

    @NotNull
    private Integer minOrderValue;

    @NotNull
    private Instant startDate;

    @NotNull
    private Integer discountValue;
    @NotNull
    private String discountType;

    @NotNull
    private Instant endDate;

    @NotNull
    private Integer usageLimit;


}