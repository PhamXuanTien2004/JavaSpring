package com.example.productservice.service.impl;

import com.example.productservice.dto.request.CategoryDto.CreateCategoryDto;
import com.example.productservice.dto.request.CategoryDto.FindByIdCategoryDto;
import com.example.productservice.dto.request.CategoryDto.UpdateNameCategoryDto;
import com.example.productservice.entity.Category;
import com.example.productservice.exception.ApplicationException;
import com.example.productservice.mapper.CategoryMapper;
import com.example.productservice.repository.CategoryRepository;
import com.example.productservice.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public Category create(CreateCategoryDto createCategoryDto) {
        Category creatingCategory = categoryMapper.fromCreate(createCategoryDto);
        creatingCategory.setIsDeleted(false);
        return categoryRepository.save(creatingCategory);
    }

    @Override
    public Category findById(FindByIdCategoryDto findByIdCategoryDto) {
        Category category = categoryRepository.findById(findByIdCategoryDto.getId())
                .orElseThrow(() -> new ApplicationException("Category not found with id: " + findByIdCategoryDto.getId()));
        if(category.getIsDeleted() == true){
            throw new ApplicationException("Category has been deleted");
        }
        return category;
    }

    @Override
    public Category updateName(UpdateNameCategoryDto updateNameCategoryDto) {
        Category category = categoryRepository.findById(updateNameCategoryDto.getId())
                .orElseThrow(() -> new ApplicationException("Category not found with id: " + updateNameCategoryDto.getId()));
        if (category.getIsDeleted() == true) {
            throw new ApplicationException("Category has been deleted");
        }

        if(categoryRepository.existsByName(updateNameCategoryDto.getName())){
            throw new ApplicationException("Category name already exists");
        }
        category.setName(updateNameCategoryDto.getName());

        return categoryRepository.save(category);
    }

    @Override
    public Category deleteById(FindByIdCategoryDto findByIdCategoryDto) {
        Category category = categoryRepository.findById(findByIdCategoryDto.getId())
                .orElseThrow(() -> new ApplicationException("Category not found with id: " + findByIdCategoryDto.getId()));
        if(category.getIsDeleted() == true){
            throw new ApplicationException("Category has been deleted");
        }
        category.setIsDeleted(true);
        category.setLastmodifiedBy("admin3");
        category.setLastmodifiedDate(Instant.now());
        return categoryRepository.save(category);
    }
}
