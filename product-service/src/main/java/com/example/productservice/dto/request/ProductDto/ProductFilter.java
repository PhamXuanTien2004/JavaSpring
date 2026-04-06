package com.example.productservice.dto.request.ProductDto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductFilter {
    private String id;

    private List<String> ids;

    private String name;

    private int price;

    private int stock;

    private String categoryId;
}
