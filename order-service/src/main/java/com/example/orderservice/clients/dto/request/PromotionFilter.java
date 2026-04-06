package com.example.orderservice.clients.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromotionFilter {
    private String code;
}
