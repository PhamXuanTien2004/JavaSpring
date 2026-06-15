package com.example.inventoryservice.service.impl;

import com.example.inventoryservice.dto.request.*;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.exception.ApplicationException;
import com.example.inventoryservice.mapper.InventoryMapper;
import com.example.inventoryservice.repository.InventoryRepository;
import com.example.inventoryservice.service.InventoryService;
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
public class InventoryServiceImpl implements InventoryService {
    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedissonClient redissonClient;

    @Override
    public Inventory create (CreateInventoryDto createInventoryDto) {
        // validate category
        Inventory creatingInventory = inventoryMapper.fromCreate(createInventoryDto);

        creatingInventory.setIsDeleted(false);
        creatingInventory.setCreatedDate(Instant.now());

        return inventoryRepository.save(creatingInventory);
    }

    @Override
    public Inventory findById (FindByIdInventoryDto findByIdInventoryDto){
        Inventory inventory = inventoryRepository.findById(findByIdInventoryDto.getId())
                .orElseThrow(() -> new ApplicationException("Inventory not found with id: " + findByIdInventoryDto.getId()));
        if(inventory.getIsDeleted() == Boolean.TRUE){
            throw new ApplicationException("Inventory has been deleted");
        }
        return inventory;
    }

    @Transactional
    @Override
    public Inventory updateStock(UpdateInventoryDto updateInventoryDto) {
        Inventory inventory = inventoryRepository.findById(updateInventoryDto.getId())
                .orElseThrow(() -> new ApplicationException("Inventory not found with id: " + updateInventoryDto.getId()));
        inventory.setLastmodifiedDate(Instant.now());
        inventory.setStock(updateInventoryDto.getStock());

        return inventoryRepository.save(inventory);


    }

    @Override
    public Inventory deleteById(FindByIdInventoryDto findByIdInventoryDto) {
        Inventory deleteInventory = inventoryRepository.findById(findByIdInventoryDto.getId())
                .orElseThrow(() -> new ApplicationException("Inventory not found with id: " + findByIdInventoryDto.getId()));
        deleteInventory.setIsDeleted(true);
        deleteInventory.setLastmodifiedDate(Instant.now());
        return inventoryRepository.save(deleteInventory);
    }

    @Override
    public List<Inventory> search(InventoryFilter filter) {
        Specification<Inventory> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.getId() != null && !filter.getId().isEmpty()) {
                predicates.add(cb.equal(root.get("id"), filter.getId()));
            }
            if (filter.getIds() != null && !filter.getIds().isEmpty()) {
                predicates.add(root.get("id").in(filter.getIds()));
            }

            if (filter.getStock() > 0) {
                predicates.add(cb.equal(root.get("stock"), filter.getStock()));
            }
            if (filter.getProductId() != null && !filter.getProductId().isEmpty()) {
                predicates.add(cb.equal(root.get("categoryId"), filter.getProductId()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return inventoryRepository.findAll(spec);
    }

    @Override
    @Transactional
    public Boolean lock(LockInventoryRequest lockInventoryRequest) {
        List<String> inventoryIds = new ArrayList<>();
        Map<String, Integer> inventoryIdQuantityMap = new HashMap<>();

        for (LockInventoryItem lockInventoryItem : lockInventoryRequest.getItems()) {
            inventoryIds.add(lockInventoryItem.getProductId());
            inventoryIdQuantityMap.put(lockInventoryItem.getInventoryId(), lockInventoryItem.getQuantity());
        }


//        Log DB
//        log.info("Start lock products : {}", productIds);
//        List<Product> products = productRepository.findByIdInForUpdate(productIds);
//        try{
//            Thread.sleep(5000);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//        for( Product product : products){
//            Integer newStock = product.getStock() - productIdQuantityMap.get(product.getId());
//            if(newStock < 0){
//                throw new ApplicationException("Quantity out of stock");
//            }
//
//            product.setStock(newStock);
//        }

        Collections.sort(productIds);
        String lockKey = "lock:products:" + String.join(",", productIds);

        RLock lock = redissonClient.getLock(lockKey);

        try {
            // Cố gắng lấy lock trong 10s - Dữ lock trong 5s
            // Nếu sau 10s đợi k có lock sẽ báo lỗi
            // Sau 5s nếu không xử lý được sẽ mt lock
            if (lock.tryLock(10, 5, TimeUnit.SECONDS)) {
                log.info("Lock products : {}", productIds);
                List<Product> products = productRepository.findByIdIn(productIds);
                for( Product product : products){
                    Integer newStock = product.getStock() - productIdQuantityMap.get(product.getId());
                    if(newStock < 0){
                        throw new ApplicationException("Quantity out of stock");
                    }

                    product.setStock(newStock);
                }
                productRepository.saveAll(products);
            }

        } catch (Exception e) {
            log.error("Lock product error {}", e.getMessage());
        } finally {
            if(lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }
        return true;


        // kafka
//        ProductLockEvent productLockEvent = productMapper.toEvent(lockProductRequest);
//        productLockEvent.setOrderId(lockProductRequest.getOrderId());
//        kafkaTemplate.send("product_locked", productLockEvent);
//        log.info("Locked product success to product_locked: [{}]", productLockEvent);
//
//        productRepository.saveAll(products);
//        return true;
    }
}

