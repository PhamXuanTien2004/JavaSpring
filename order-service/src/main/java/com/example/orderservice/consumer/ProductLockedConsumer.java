package com.example.orderservice.consumer;

import com.example.orderservice.common.OrderStatus;
import com.example.orderservice.consumer.dto.ProductLockedEvent;
import com.example.orderservice.dto.request.UpdateStatusOrder;
import com.example.orderservice.service.OrderService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductLockedConsumer {
    private final OrderService orderService;
    private ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "product_locked")
    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 2000, multiplier = 2.0)
    )
    public void handleProductLockedEvent(String productString)  throws JsonProcessingException {
        ProductLockedEvent productLockedEvent = objectMapper.readValue(productString, ProductLockedEvent.class);
        log.info("Received product message: {}", productLockedEvent);

        UpdateStatusOrder updateStatusOrder = new UpdateStatusOrder();
        updateStatusOrder.setId(productLockedEvent.getId());
        updateStatusOrder.setStatus(OrderStatus.PREPARED.toString());

        orderService.updateStatus(updateStatusOrder);
        log.info("Order updated status: {}", updateStatusOrder.getStatus());
    }
}
