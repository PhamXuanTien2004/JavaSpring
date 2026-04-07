package com.example.productservice.service.impl;

import com.example.productservice.dto.request.CreateProductDto;
import com.example.productservice.dto.request.ProductDto.*;
import com.example.productservice.entity.Product;
import com.example.productservice.exception.ApplicationException;
import com.example.productservice.mapper.ProductMapper;
import com.example.productservice.repository.ProductRepository;
import com.example.productservice.service.ProductService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    public Product create (CreateProductDto createProductDto) {
        // validate category
        Product creatingProduct = productMapper.fromCreate(createProductDto);

        creatingProduct.setIsDeleted(false);
        creatingProduct.setCreatedDate(Instant.now());

        return productRepository.save(creatingProduct);
    }

    @Override
    public Product findById (FindByIdProductDto findByIdProductDto){
        Product product = productRepository.findById(findByIdProductDto.getId())
                .orElseThrow(() -> new ApplicationException("Product not found with id: " + findByIdProductDto.getId()));
        if(product.getIsDeleted() == Boolean.FALSE){
            throw new ApplicationException("Product has been deleted");
        }
        return product;
    }
    @Override
    @Transactional // Quan trọng để đảm bảo tính toàn vẹn dữ liệu khi update - rollback
    public Product updatePrice (UpdateProductDto updateProductDto) {
        Product product = productRepository.findById(updateProductDto.getId())
                .orElseThrow(() -> new ApplicationException("Product not found with id: " + updateProductDto.getId()));
        product.setLastmodifiedDate(Instant.now());
        product.setPrice(updateProductDto.getPrice());

        return productRepository.save(product);


    }

    @Override
    public Product deleteById(FindByIdProductDto findByIdProductDto) {
        Product deleteProduct = productRepository.findById(findByIdProductDto.getId())
                .orElseThrow(() -> new ApplicationException("Product not found with id: " + findByIdProductDto.getId()));
        deleteProduct.setIsDeleted(true);
        deleteProduct.setLastmodifiedDate(Instant.now());
        return productRepository.save(deleteProduct);
    }

    @Override
    public List<Product> search(ProductFilter productFilter) {
        // Phai lam specification
        return productRepository.findByIdIn(productFilter.getIds());

    }

    @Override
    @Transactional
    public Boolean lock(LockProductRequest lockProductRequest) {
        List<String> productIds = new ArrayList<>();
        Map<String, Integer> productIdQuantityMap = new HashMap<>();

        for (LockProductItem lockProductItem : lockProductRequest.getItems()) {

            productIds.add(lockProductItem.getProductId());

            productIdQuantityMap.put(lockProductItem.getProductId(), lockProductItem.getQuantity());
        }


        List<Product> products = productRepository.findByIdIn(productIds);

        for( Product product : products){
            Integer newStock = product.getStock() - productIdQuantityMap.get(product.getId());
            if(newStock < 0){
                throw new ApplicationException("Quantity out of stock");
            }

            product.setStock(newStock);
        }
        productRepository.saveAll(products);
        return true;
    }
}
