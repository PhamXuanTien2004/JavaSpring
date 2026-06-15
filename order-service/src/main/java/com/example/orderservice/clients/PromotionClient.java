package com.example.orderservice.clients;

import com.example.orderservice.clients.dto.request.LockPromotionRequest;
import com.example.orderservice.clients.dto.request.PromotionFilter;
import com.example.orderservice.clients.dto.response.PromotionResponse;

public interface PromotionClient {
    PromotionResponse search(PromotionFilter promotionFilter);
    Boolean lock(LockPromotionRequest promotionRequest);
}
