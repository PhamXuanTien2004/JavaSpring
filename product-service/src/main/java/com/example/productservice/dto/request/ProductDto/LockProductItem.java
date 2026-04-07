package com.example.productservice.dto.request.ProductDto;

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
