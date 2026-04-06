package com.example.productservice.mapper;

import com.example.productservice.dto.request.CategoryDto.CreateCategoryDto;
import com.example.productservice.entity.Category;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    Category fromCreate(CreateCategoryDto createCategoryDto);
}
