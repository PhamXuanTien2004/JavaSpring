package com.example.orderservice.clients;

import com.example.orderservice.clients.dto.request.PromotionFilter;
import com.example.orderservice.clients.dto.request.UpdatePromotion;
import com.example.orderservice.clients.dto.respone.PromotionResponse;

public interface PromotionClient {
    PromotionResponse search(PromotionFilter promotionFilter);
    Boolean update(UpdatePromotion updatePromotion);
}
