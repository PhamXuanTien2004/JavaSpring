package com.example.orderservice.clients.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LockInventoryRequest {
    @NotEmpty
    private String productId;

    @NotEmpty
    private Integer stock;

}