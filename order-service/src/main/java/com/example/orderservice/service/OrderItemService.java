package com.example.orderservice.service;

import com.example.orderservice.dto.request.CreateOrderItem;
import com.example.orderservice.dto.response.OrderItemResponse;

public interface OrderItemService {
    OrderItemResponse create (CreateOrderItem createOrderItem);
}
