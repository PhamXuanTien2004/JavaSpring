package com.example.productservice.dto.request;

import com.example.productservice.entity.Product;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductDto {
    @NotEmpty
    private String name;

    @NotNull
    @Positive
    private Integer price;

    @NotNull
    private Integer stock;

    @NotEmpty
    private String categoryId;
}
