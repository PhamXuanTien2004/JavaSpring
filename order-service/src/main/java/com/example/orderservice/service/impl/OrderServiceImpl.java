package com.example.orderservice.service.impl;

import com.example.orderservice.clients.ProductClient;
import com.example.orderservice.clients.PromotionClient;
import com.example.orderservice.clients.dto.request.ProductFilter;
import com.example.orderservice.clients.dto.request.PromotionFilter;
import com.example.orderservice.clients.dto.request.PromotionUpdate;
import com.example.orderservice.clients.dto.respone.ProductResponse;
import com.example.orderservice.clients.dto.respone.ProductResponse;
import com.example.orderservice.clients.dto.respone.PromotionResponse;
import com.example.orderservice.common.OrderStatus;
import com.example.orderservice.dto.request.CreateOrderDto;
import com.example.orderservice.dto.request.OrderItemDto;
import com.example.orderservice.dto.response.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.exception.ApplicationException;
import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.repository.OrderItemRepository;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.service.OrderService;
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
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderMapper orderMapper;
    private final ProductClient  productClient;
    private final PromotionClient promotionClient;

    @Override
    @Transactional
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

        // Nhận data từ product và promotion
        List<ProductResponse> productRespones = productClient.search(productFilter);
        PromotionResponse promotionResponse = promotionClient.search(promotionFilter);

        Map<String, ProductResponse> productPriceMap = new HashMap<>();
        for (ProductResponse productRespone: productRespones) {
            productPriceMap.put(productRespone.getId(), productRespone);
        }

        Order order = new Order();
        order.setCustomerId(createOrderDto.getCustomerId());
        order.setStatus(OrderStatus.NEW.name());
        order.setTotalAmount(0);
        Order savedOrder = orderRepository.save(order);

        // Tinh tong gia
        int total = 0 ;

        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderItemDto orderItemDtor: orderItemDtos) {

            ProductResponse productPrice = productPriceMap.get(orderItemDtor.getProductId());
            if(productPrice == null) {
                throw new ApplicationException("Product not found");
            }
            if (productPrice.getStock()<= 0 )
            {
                throw new ApplicationException("Đã hết hàng");
            }

            OrderItem item = new OrderItem();
            item.setOrderId(savedOrder.getId());
            item.setProductId(orderItemDtor.getProductId());
            item.setQuantity(orderItemDtor.getQuantity());
            item.setPrice(productPrice.getPrice());

            orderItems.add(item);
            total += item.getPrice() * item.getQuantity();

        }
        // Validate với promotion
        if (promotionResponse != null) {
            Instant now = Instant.now();

            if (promotionResponse.getStartDate().isAfter(now) || promotionResponse.getEndDate().isBefore(now)) {
                throw new RuntimeException("Khuyến mãi chưa đến hạn hoặc đã quá hạn sử dụng");
            }

            if (promotionResponse.getUsageLimit() <= 0){
                throw new RuntimeException("Đã hết mã giảm giá");
            }

            if (promotionResponse.getMinOrderValue() > total){
                throw new RuntimeException("Đơn hàng không đủ điều kiện giá tối thiểu: " + promotionResponse.getMinOrderValue());
            }
        }
        total -= total*promotionResponse.getDiscountValue()/100;
        orderItemRepository.saveAll(orderItems);
        savedOrder.setTotalAmount(total);

        // Update UsageLimit trong Promotion

        PromotionUpdate callUpdatePromotion = PromotionUpdate
                .builder()
                .code(createOrderDto.getCodePromotion())
                .usageLimit(promotionResponse.getUsageLimit()-1)
                .build();




        return orderMapper.to(orderRepository.save(savedOrder));

    }
}
