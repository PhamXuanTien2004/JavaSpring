package com.example.productservice.mapper;

import com.example.productservice.dto.request.CreateProductDto;
import com.example.productservice.dto.request.ProductDto.LockProductRequest;
import com.example.productservice.entity.Product;
import com.example.productservice.event.ProductLockEvent;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    Product fromCreate (CreateProductDto createProductDto);
    ProductLockEvent toEvent(LockProductRequest  lockProductRequest);

}
