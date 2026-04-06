package com.example.orderservice.clients.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromotionUpdate {
    private String code;
    private Integer usageLimit;
}
