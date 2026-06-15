package com.example.orderservice.service.impl;

import com.example.orderservice.dto.request.CreateOrderItem;
import com.example.orderservice.dto.response.OrderItemResponse;
import com.example.orderservice.service.OrderItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderItemServiceImpl implements OrderItemService {
    @Override
    public OrderItemResponse create(CreateOrderItem createOrderItem) {
        return null;
    }
}
