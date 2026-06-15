package com.example.inventoryservice.consumers;

import com.example.inventoryservice.consumers.dto.OrderCreatedEvent;
import com.example.inventoryservice.dto.request.LockInventoryItem;
import com.example.inventoryservice.dto.request.LockInventoryRequest;
import com.example.inventoryservice.service.InventoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedConsumer {
    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper ;

    @KafkaListener(topics = "order_created")
//    @RetryableTopic(
//            attempts = "4",
//            backoff = @Backoff(delay = 2000, multiplier = 2)
//    )
    public void handleOrderCreatedEvent(String orderString) throws JsonProcessingException {
        OrderCreatedEvent orderCreatedEvent = objectMapper.readValue(orderString, OrderCreatedEvent.class);
        log.info("Recevice order message {}", orderCreatedEvent);

//        if( orderCreatedEvent != null) {
//            throw new RuntimeException("Customize exception");
//        }

        List<LockInventoryItem> lockInventoryItems = new ArrayList<>();

        orderCreatedEvent.getOrderItems().forEach(orderItem -> {
            LockInventoryItem lockInventoryItem = new LockInventoryItem();
            lockInventoryItem.setInventoryId(orderItem.getProductId());
            lockInventoryItem.setStock(orderItem.getQuantity());
            lockInventoryItems.add(lockInventoryItem);
        });

        LockInventoryRequest lockInventoryRequest = new LockInventoryRequest();
        lockInventoryRequest.setItems(lockInventoryItems);

        inventoryService.lock(lockInventoryRequest);
        log.info("Success to lock Inventory item of {}", orderCreatedEvent.getId());
    }
}
