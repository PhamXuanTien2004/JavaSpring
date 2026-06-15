package com.example.inventoryservice.service.impl;

import com.example.inventoryservice.dto.request.*;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.event.InventoryLockEvent;
import com.example.inventoryservice.exception.ApplicationException;
import com.example.inventoryservice.mapper.InventoryMapper;
import com.example.inventoryservice.repository.InventoryRepository;
import com.example.inventoryservice.service.InventoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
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
    private final ObjectMapper objectMapper;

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
        Inventory inventory = inventoryRepository.findById(findByIdInventoryDto.getProductId())
                .orElseThrow(() -> new ApplicationException("Inventory not found with id: " + findByIdInventoryDto.getProductId()));
        if(inventory.getIsDeleted() == Boolean.TRUE){
            throw new ApplicationException("Inventory has been deleted");
        }
        return inventory;
    }

    @Transactional
    @Override
    public Inventory updateStock(UpdateInventoryDto updateInventoryDto) {
        Inventory inventory = inventoryRepository.findById(updateInventoryDto.getProductId())
                .orElseThrow(() -> new ApplicationException("Inventory not found with id: " + updateInventoryDto.getProductId()));
        inventory.setLastmodifiedDate(Instant.now());
        inventory.setStock(updateInventoryDto.getStock());

        return inventoryRepository.save(inventory);


    }

    @Override
    public Inventory deleteById(FindByIdInventoryDto findByIdInventoryDto) {
        Inventory deleteInventory = inventoryRepository.findById(findByIdInventoryDto.getProductId())
                .orElseThrow(() -> new ApplicationException("Inventory not found with id: " + findByIdInventoryDto.getProductId()));
        deleteInventory.setIsDeleted(true);
        deleteInventory.setLastmodifiedDate(Instant.now());
        return inventoryRepository.save(deleteInventory);
    }

    @Override
    public List<Inventory> search(InventoryFilter filter) {

        Specification<Inventory> spec = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (filter.getIds() != null && !filter.getIds().isEmpty()) {

                predicates.add(
                        root.get("productId").in(filter.getIds())
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return inventoryRepository.findAll(spec);
    }

    @Override
    @Transactional
    @SneakyThrows(JsonProcessingException.class)
    public Boolean lock(LockInventoryRequest lockInventoryRequest) {
        List<String> inventoryIds = new ArrayList<>();
        Map<String, Integer> inventoryIdQuantityMap = new HashMap<>();

        for (LockInventoryItem lockInventoryItem : lockInventoryRequest.getItems()) {
            if (lockInventoryItem.getInventoryId() == null) {
                continue;
            }
            inventoryIds.add(lockInventoryItem.getInventoryId());
            inventoryIdQuantityMap.put(lockInventoryItem.getInventoryId(), lockInventoryItem.getStock());
        }


        Collections.sort(inventoryIds);
        String lockKey = "lock:inventorys:" + String.join(",", inventoryIds);

        RLock lock = redissonClient.getLock(lockKey);

        try {
            // Cố gắng lấy lock trong 10s - Dữ lock trong 5s
            // Nếu sau 10s đợi k có lock sẽ báo lỗi
            // Sau 5s nếu không xử lý được sẽ mt lock
            if (lock.tryLock(20, 30, TimeUnit.SECONDS)) {
                log.info("Lock inventorys : {}", inventoryIds);
                List<Inventory> inventorys = inventoryRepository.findByProductIdIn(inventoryIds);
                for( Inventory inventory : inventorys){
                    Integer newStock = inventory.getStock() - inventoryIdQuantityMap.get(inventory.getProductId());
                    if(newStock < 0){
                        throw new ApplicationException("Quantity out of stock");
                    }

                    inventory.setStock(newStock);
                }
                inventoryRepository.saveAll(inventorys);
            }

        } catch (Exception e) {
            log.error("Lock inventory error {}", e.getMessage());
        } finally {
            if(lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }


        // kafka
        InventoryLockEvent inventoryLockEvent = inventoryMapper.toEvent(lockInventoryRequest);
        inventoryLockEvent.setOrderId(lockInventoryRequest.getOrderId());
        String message = objectMapper.writeValueAsString(inventoryLockEvent);
        kafkaTemplate.send("product_locked", inventoryLockEvent);
        log.info("Locked product success to product_locked: [{}]", inventoryLockEvent);


        return true;
    }
}

