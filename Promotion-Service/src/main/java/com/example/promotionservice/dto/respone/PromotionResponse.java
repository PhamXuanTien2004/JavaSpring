package com.example.promotionservice.dto.respone;

import com.example.promotionservice.entity.DiscountType;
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
    private DiscountType discountType;

    @NotNull
    private Integer minOrderValue;

    @NotNull
    private Instant startDate;

    @NotNull
    private Instant endDate;

    @NotNull
    private Integer usageLimit;
}
