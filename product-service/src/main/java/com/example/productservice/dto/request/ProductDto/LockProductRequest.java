package com.example.productservice.dto.request.ProductDto;

import com.example.productservice.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LockProductRequest {
    private List<LockProductItem> items;
    private String orderId;
}
