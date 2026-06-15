package com.example.orderservice.dto.response;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse  {

    private String id;

    private String orderId;

    private String productId;

    private Integer price;

    private Integer quantity;

    private Instant createdDate;

    private String createdBy;

    private Instant lastmodifiedDate;

    private String lastmodifiedBy;
}
