package com.example.orderservice.events;

import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderCreatedEvent extends Order {
    private List<OrderItem> orderItems;
}
