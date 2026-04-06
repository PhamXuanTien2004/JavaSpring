package com.example.productservice.service;

import com.example.productservice.dto.request.CategoryDto.CreateCategoryDto;
import com.example.productservice.dto.request.CategoryDto.FindByIdCategoryDto;
import com.example.productservice.dto.request.CategoryDto.UpdateNameCategoryDto;
import com.example.productservice.entity.Category;

public interface CategoryService {
    Category create(CreateCategoryDto createCategoryDto);
    Category findById(FindByIdCategoryDto findByIdCategoryDto);
    Category updateName(UpdateNameCategoryDto updateNameCategoryDto);
    Category deleteById (FindByIdCategoryDto findByIdCategoryDto);
}
