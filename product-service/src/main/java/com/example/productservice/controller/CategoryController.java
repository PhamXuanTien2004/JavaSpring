package com.example.productservice.controller;

import com.example.productservice.common.BaseResponse;
import com.example.productservice.dto.request.CategoryDto.CreateCategoryDto;
import com.example.productservice.dto.request.CategoryDto.FindByIdCategoryDto;
import com.example.productservice.dto.request.CategoryDto.UpdateNameCategoryDto;
import com.example.productservice.entity.Category;
import com.example.productservice.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/categories")
public class CategoryController {
    private final CategoryService categoryService;

    @PostMapping("/create")
    public ResponseEntity<BaseResponse<Category>> create(@Valid @RequestBody CreateCategoryDto createCategoryDto){
        return ResponseEntity.status(HttpStatus.CREATED).body(new BaseResponse<>(categoryService.create(createCategoryDto), "Created"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<Category>> findById(@PathVariable String id){
        FindByIdCategoryDto findByIdCategoryDto = new FindByIdCategoryDto(id);

        Category category = categoryService.findById(findByIdCategoryDto);

        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(category, "Success"));
    }

    @PatchMapping("/update-name")
    public ResponseEntity<BaseResponse<Category>> updatePrice(@Valid @RequestBody UpdateNameCategoryDto updateNameCategoryDto){
        Category updatedNameCategory = categoryService.updateName(updateNameCategoryDto);

        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(updatedNameCategory, "Price updated successfully"));
    }

//    @DeleteMapping("/delete/{id}")
//    public ResponseEntity<BaseResponse<Product>> deleteById(@PathVariable String id){
//        FindByIdProductDto findByIdProductDto = new FindByIdProductDto(id);
//        Product product = productService.deleteById(findByIdProductDto);
//        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(product, "Success"));
//    }
}
