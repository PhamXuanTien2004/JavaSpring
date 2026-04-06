package com.example.promotionservice.dto.request;

import com.example.promotionservice.entity.DiscountType;
import jakarta.validation.constraints.NotEmpty;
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
public class UpdatePromotion {
    @NotNull
    private String code;

    private String name;

    private DiscountType discountType;

    private Integer minOrderValue;

    private Instant startDate;

    private Instant endDate;

    private Integer usageLimit;
}
