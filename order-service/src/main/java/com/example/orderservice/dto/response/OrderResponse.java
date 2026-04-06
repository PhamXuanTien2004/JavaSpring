package com.example.orderservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private String id;

    private String customerId;

    private String status;

    private Integer totalAmount;

    private Boolean isDeleted;

    private Instant createdDate;

    private String createdBy;

    private Instant lastmodifiedDate;

    private String lastmodifiedBy;
}
