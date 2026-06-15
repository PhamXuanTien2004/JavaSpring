package com.example.orderservice.service;

import com.example.orderservice.dto.request.CreateOrderDto;
import com.example.orderservice.dto.request.UpdateStatusOrder;
import com.example.orderservice.dto.response.OrderResponse;
import com.example.orderservice.entity.Order;

public interface OrderService {
    OrderResponse create (CreateOrderDto createOrderDto);
    Order updateStatus (UpdateStatusOrder updateStatusOrder);
}
