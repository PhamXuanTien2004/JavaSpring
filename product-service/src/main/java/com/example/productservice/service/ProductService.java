package com.example.productservice.service;

import com.example.productservice.dto.request.CreateProductDto;
import com.example.productservice.dto.request.ProductDto.FindByIdProductDto;
import com.example.productservice.dto.request.ProductDto.LockProductRequest;
import com.example.productservice.dto.request.ProductDto.ProductFilter;
import com.example.productservice.dto.request.ProductDto.UpdateProductDto;
import com.example.productservice.entity.Product;

import java.util.List;

public interface ProductService {
    Product create (CreateProductDto createProductDto);
    Product findById(FindByIdProductDto findByIdProductDto);
    Product updatePrice(UpdateProductDto updateProductDto);
    Product deleteById (FindByIdProductDto findByIdProductDto);
    List<Product> search(ProductFilter productFilter);
//    Boolean lock(LockProductRequest  lockProductRequest);
}
