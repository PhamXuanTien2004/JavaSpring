package com.example.orderservice.clients;

import com.example.orderservice.clients.dto.request.PromotionFilter;
import com.example.orderservice.clients.dto.request.PromotionUpdate;
import com.example.orderservice.clients.dto.respone.PromotionResponse;

public interface PromotionClient {
    PromotionResponse search(PromotionFilter promotionFilter);
    PromotionResponse update(PromotionUpdate promotionUpdate);
}
