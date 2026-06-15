package com.example.orderservice.mapper;

import com.example.orderservice.dto.response.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.events.OrderCreatedEvent;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderResponse to(Order order);
    OrderCreatedEvent toEvent(Order order);
}
