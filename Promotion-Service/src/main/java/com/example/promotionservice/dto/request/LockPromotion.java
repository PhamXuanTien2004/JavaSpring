package com.example.promotionservice.dto.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LockPromotion {

    private String orderId;

    private String customerId;

    private String code;

    private Boolean status;
}