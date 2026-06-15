package com.example.promotionservice.consumers;

import com.example.promotionservice.consumers.dto.OrderCreatedEvent;
import com.example.promotionservice.dto.request.LockPromotion;
import com.example.promotionservice.service.PromotionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedConsumer {
    private final PromotionService promotionService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "order_created")
//    @RetryableTopic(
//            attempts = "4",
//            backoff = @Backoff(delay = 2000, multiplier = 2)
//    )
    public void handleOrderCreatedEvent(String orderString) throws JsonProcessingException {
        OrderCreatedEvent event = objectMapper.readValue(orderString, OrderCreatedEvent.class);
        log.info("Recevice order message {}", event);

        if (event.getPromotionCode() == null || event.getPromotionCode().isBlank()) {
            log.info("Order {} does not use promotion", event.getId());
            return;
        }

        LockPromotion request = new LockPromotion();

        request.setOrderId(event.getId());
        request.setCustomerId(event.getCustomerId());
        request.setCode(event.getPromotionCode());

        promotionService.lock(request);

        log.info("Success lock promotion for order {}", event.getId());
    }
}
