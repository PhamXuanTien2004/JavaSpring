package com.example.productservice.consumers;

import com.example.productservice.consumers.dto.OrderCreatedEvent;
import com.example.productservice.dto.request.ProductDto.LockProductItem;
import com.example.productservice.dto.request.ProductDto.LockProductRequest;
import com.example.productservice.service.ProductService;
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
    private final ProductService productService;
    private final ObjectMapper objectMapper = new ObjectMapper();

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

        List<LockProductItem> lockProductItems = new ArrayList<>();

        orderCreatedEvent.getOrderItems().forEach(orderItem -> {
            LockProductItem lockProductItem = new LockProductItem();
            lockProductItem.setProductId(orderItem.getProductId());
            lockProductItem.setQuantity(orderItem.getQuantity());
            lockProductItems.add(lockProductItem);
        });

        LockProductRequest lockProductRequest = new LockProductRequest();
        lockProductRequest.setItems(lockProductItems);

//        productService.lock(lockProductRequest);
//        log.info("Success to lock product item of {}", orderCreatedEvent.getId());
    }
}
