package com.example.orderservice.clients.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LockProductItem {
    @NotEmpty
    private String productId;

    @NonNull
    private Integer quantity;
}
