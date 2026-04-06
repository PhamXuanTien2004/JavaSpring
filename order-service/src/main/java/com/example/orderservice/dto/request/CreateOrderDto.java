package com.example.orderservice.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderDto {
    @NotNull
    private String customerId;

    private String code;

    @NotEmpty
    @Valid
    private List<OrderItemDto> orderItems;

    private String codePromotion;

    @NotNull
    private Integer totalAmount;
}
