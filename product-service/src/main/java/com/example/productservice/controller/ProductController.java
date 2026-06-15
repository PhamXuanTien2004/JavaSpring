package com.example.productservice.controller;

import com.example.productservice.common.BaseResponse;
import com.example.productservice.dto.request.CreateProductDto;
import com.example.productservice.dto.request.ProductDto.FindByIdProductDto;
import com.example.productservice.dto.request.ProductDto.LockProductRequest;
import com.example.productservice.dto.request.ProductDto.ProductFilter;
import com.example.productservice.dto.request.ProductDto.UpdateProductDto;
import com.example.productservice.entity.Product;
import com.example.productservice.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService productService;

    @PostMapping
    public ResponseEntity<BaseResponse<Product>> create(@Valid @RequestBody CreateProductDto createProductDto){
        return ResponseEntity.status(HttpStatus.CREATED).body(new BaseResponse<>(productService.create(createProductDto), "Created"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<Product>> findById(@PathVariable String id){
        FindByIdProductDto findByIdProductDto = new FindByIdProductDto(id);

        Product product = productService.findById(findByIdProductDto);

        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(product, "Success"));
    }

    @PatchMapping("/update-price")
    public ResponseEntity<BaseResponse<Product>> updatePrice(@Valid @RequestBody UpdateProductDto updateProductDto){
        Product updatedProduct = productService.updatePrice(updateProductDto);

        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(updatedProduct, "Price updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<BaseResponse<Product>> deleteById(@PathVariable String id){
        FindByIdProductDto findByIdProductDto = new FindByIdProductDto(id);
        Product product = productService.deleteById(findByIdProductDto);
        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(product, "Success"));
    }

    @PostMapping("/search")
    public ResponseEntity<BaseResponse<List<Product>>> search(@RequestBody ProductFilter productFilter) {
        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(productService.search(productFilter), "Success"));

    }

//    @PutMapping("/lock")
//    public ResponseEntity<BaseResponse<Boolean>> lock(@Valid @RequestBody LockProductRequest lockProductRequest){
//        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(productService.lock(lockProductRequest), "Locked"));
//    }

}
// CRUD product
