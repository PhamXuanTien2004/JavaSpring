package com.example.productservice.consumers.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderItem {
    private String id;

    private String orderId;

    private String productId;

    private Integer price;

    private Integer quantity;
}
