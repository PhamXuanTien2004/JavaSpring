package com.example.orderservice.consumer.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class Product {
    private String id;

    private String name;

    private int price;

    private int stock;

    private String categoryId;
}
