package com.example.productservice.mapper;

import com.example.productservice.dto.request.CreateProductDto;
import com.example.productservice.entity.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    Product fromCreate (CreateProductDto createProductDto);
}
