package com.example.orderservice.service.impl;

import com.example.orderservice.clients.InventoryClient;
import com.example.orderservice.clients.ProductClient;
import com.example.orderservice.clients.PromotionClient;
import com.example.orderservice.clients.dto.request.*;
import com.example.orderservice.clients.dto.response.InventoryResponse;
import com.example.orderservice.clients.dto.response.ProductResponse;
import com.example.orderservice.clients.dto.response.PromotionResponse;
import com.example.orderservice.common.OrderStatus;
import com.example.orderservice.dto.request.CreateOrderDto;
import com.example.orderservice.dto.request.OrderItemDto;
import com.example.orderservice.dto.request.UpdateStatusOrder;
import com.example.orderservice.dto.response.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.events.OrderCreatedEvent;
import com.example.orderservice.exception.ApplicationException;
import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.repository.OrderItemRepository;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.service.OrderService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderMapper orderMapper;
    private final ProductClient  productClient;
    private final PromotionClient promotionClient;
    private final KafkaTemplate <String, Object> kafkaTemplate;
    private final InventoryClient inventoryClient;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    @SneakyThrows(JsonProcessingException.class)
    public OrderResponse create(CreateOrderDto createOrderDto) {
        // validate sp
        List<OrderItemDto>  orderItemDtos = createOrderDto.getOrderItems();
        List<String>  productIds = new ArrayList<>();
        for (OrderItemDto orderItemDtor: orderItemDtos) {
            productIds.add(orderItemDtor.getProductId());
        }
        // lay thong tin product - promotion
        ProductFilter productFilter = ProductFilter
                .builder()
                .ids(productIds)
                .build();
        PromotionFilter promotionFilter = PromotionFilter
                .builder()
                .code(createOrderDto.getCodePromotion())
                .build();

        InventoryFilter inventoryFilter = InventoryFilter
                .builder()
                .ids(productIds)
                .build();

        // Nhận data từ product và promotion
        List<ProductResponse> productResponses = productClient.search(productFilter);
        PromotionResponse promotionResponse = promotionClient.search(promotionFilter);
        List<InventoryResponse> inventoryResponses = inventoryClient.search(inventoryFilter);

        Map<String, ProductResponse> productPriceMap = new HashMap<>();
        for (ProductResponse productRespone: productResponses) {
            productPriceMap.put(productRespone.getId(), productRespone);
        }

        Map<String, Integer> inventoryStockMap = new HashMap<>();
        for (InventoryResponse inventoryResponse: inventoryResponses) {
            inventoryStockMap.put(inventoryResponse.getProductId(), inventoryResponse.getStock());
        }

        int total = 0 ;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemDto orderItemDto : orderItemDtos) {

            ProductResponse productResponse =
                    productPriceMap.get(orderItemDto.getProductId());

            if (productResponse == null) {
                throw new ApplicationException("Product not found");
            }

            Integer stock = inventoryStockMap.get(orderItemDto.getProductId());

            if (stock == null) {
                throw new ApplicationException("Product not found in inventory: "
                        + orderItemDto.getProductId());
            }
            if(stock <= 0) {
                throw new ApplicationException("Hết hàng r");
            }

            if (orderItemDto.getQuantity() > stock) {
                throw new ApplicationException("Không đủ hàng nh");
            }

            if (orderItemDto.getQuantity() <= 0) {
                throw new ApplicationException("Quantity must be greater than 0");
            }

            OrderItem item = new OrderItem();

            item.setProductId(orderItemDto.getProductId());
            item.setQuantity(orderItemDto.getQuantity());
            item.setPrice(productResponse.getPrice());

            orderItems.add(item);

            total += item.getPrice() * item.getQuantity();

        }


        if (promotionResponse != null) {

            Instant now = Instant.now();

            if (promotionResponse.getStartDate() != null
                    && promotionResponse.getStartDate().isAfter(now)) {
                throw new ApplicationException("Khuyến mãi chưa bắt đầu");
            }

            if (promotionResponse.getEndDate() != null
                    && promotionResponse.getEndDate().isBefore(now)) {
                throw new ApplicationException("Khuyến mãi đã hết hạn");
            }

            if (promotionResponse.getUsageLimit() <= 0) {
                throw new ApplicationException("Đã hết mã giảm giá");
            }

            if (promotionResponse.getMinOrderValue() > total) {
                throw new ApplicationException(
                        "Đơn hàng không đủ điều kiện giá tối thiểu"
                );
            }

            if ("PERCENT".equals(promotionResponse.getDiscountType())) {

                total -= total * promotionResponse.getDiscountValue() / 100;

            } else if ("AMOUNT".equals(promotionResponse.getDiscountType())) {

                total -= promotionResponse.getDiscountValue();
            }

            if (total < 0) {
                total = 0;
            }

        }

        Order order = new Order();
        order.setCustomerId(createOrderDto.getCustomerId());
        order.setStatus(OrderStatus.NEW.name());
        order.setTotalAmount(total);
        order.setPromotionCode(promotionResponse != null ? promotionResponse.getCode() : null);

        Order savedOrder = orderRepository.save(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(savedOrder.getId());
        }
        List<OrderItem> createdOrderItems = orderItemRepository.saveAll(orderItems);

        OrderCreatedEvent event = orderMapper.toEvent(savedOrder);
        event.setOrderItems(createdOrderItems);

            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send("order_created", message);

            log.info("Gửi message thành công: {}", message);


        return orderMapper.to(savedOrder);

    }

    @Override
    public Order updateStatus(UpdateStatusOrder updateStatusOrder) {
        Order order = orderRepository.findById(updateStatusOrder.getId())
                .orElseThrow(() -> new ApplicationException("Order not found"));
        order.setStatus(updateStatusOrder.getStatus());

        return orderRepository.save(order);
    }
}
