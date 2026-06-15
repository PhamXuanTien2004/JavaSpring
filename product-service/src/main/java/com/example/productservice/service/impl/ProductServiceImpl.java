package com.example.productservice.service.impl;

import com.example.productservice.dto.request.CreateProductDto;
import com.example.productservice.dto.request.ProductDto.*;
import com.example.productservice.entity.Product;
import com.example.productservice.event.ProductLockEvent;
import com.example.productservice.exception.ApplicationException;
import com.example.productservice.mapper.ProductMapper;
import com.example.productservice.repository.ProductRepository;
import com.example.productservice.service.ProductService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import jakarta.persistence.criteria.Predicate;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedissonClient redissonClient;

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
        if(product.getIsDeleted() == Boolean.TRUE){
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
    public List<Product> search(ProductFilter filter) {
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.getId() != null && !filter.getId().isEmpty()) {
                predicates.add(cb.equal(root.get("id"), filter.getId()));
            }
            if (filter.getIds() != null && !filter.getIds().isEmpty()) {
                predicates.add(root.get("id").in(filter.getIds()));
            }
            if (filter.getName() != null && !filter.getName().isEmpty()) {
                predicates.add(cb.like(
                        cb.lower(root.get("name")),
                        "%" + filter.getName().toLowerCase() + "%"
                ));
            }
            if (filter.getPrice() > 0) {
                predicates.add(cb.equal(root.get("price"), filter.getPrice()));
            }
            if (filter.getStock() > 0) {
                predicates.add(cb.equal(root.get("stock"), filter.getStock()));
            }
            if (filter.getCategoryId() != null && !filter.getCategoryId().isEmpty()) {
                predicates.add(cb.equal(root.get("categoryId"), filter.getCategoryId()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return productRepository.findAll(spec);
    }

//    @Override
//    @Transactional
//    public Boolean lock(LockProductRequest lockProductRequest) {
//        List<String> productIds = new ArrayList<>();
//        Map<String, Integer> productIdQuantityMap = new HashMap<>();
//
//        for (LockProductItem lockProductItem : lockProductRequest.getItems()) {
//            productIds.add(lockProductItem.getProductId());
//            productIdQuantityMap.put(lockProductItem.getProductId(), lockProductItem.getQuantity());
//        }
//
//
////        Log DB
////        log.info("Start lock products : {}", productIds);
////        List<Product> products = productRepository.findByIdInForUpdate(productIds);
////        try{
////            Thread.sleep(5000);
////        } catch (InterruptedException e) {
////            throw new RuntimeException(e);
////        }
////        for( Product product : products){
////            Integer newStock = product.getStock() - productIdQuantityMap.get(product.getId());
////            if(newStock < 0){
////                throw new ApplicationException("Quantity out of stock");
////            }
////
////            product.setStock(newStock);
////        }
//
//        Collections.sort(productIds);
//        String lockKey = "lock:products:" + String.join(",", productIds);
//
////        RLock lock = redissonClient.getLock(lockKey);
////
////        try {
////            // Cố gắng lấy lock trong 10s - Dữ lock trong 5s
////            // Nếu sau 10s đợi k có lock sẽ báo lỗi
////            // Sau 5s nếu không xử lý được sẽ mt lock
////            if (lock.tryLock(10, 5, TimeUnit.SECONDS)) {
////                log.info("Lock products : {}", productIds);
////                List<Product> products = productRepository.findByIdIn(productIds);
////                for( Product product : products){
////                    Integer newStock = product.getStock() - productIdQuantityMap.get(product.getId());
////                    if(newStock < 0){
////                        throw new ApplicationException("Quantity out of stock");
////                    }
////
////                    product.setStock(newStock);
////                }
////                productRepository.saveAll(products);
////            }
////
////        } catch (Exception e) {
////            log.error("Lock product error {}", e.getMessage());
////        } finally {
////            if(lock.isHeldByCurrentThread()){
////                lock.unlock();
////            }
////        }
//        return true;
//
//
//        // kafka
////        ProductLockEvent productLockEvent = productMapper.toEvent(lockProductRequest);
////        productLockEvent.setOrderId(lockProductRequest.getOrderId());
////        kafkaTemplate.send("product_locked", productLockEvent);
////        log.info("Locked product success to product_locked: [{}]", productLockEvent);
////
////        productRepository.saveAll(products);
////        return true;
//    }
}
