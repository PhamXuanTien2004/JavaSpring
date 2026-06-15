package com.example.promotionservice.service;

import com.example.promotionservice.dto.request.CreatePromotion;
import com.example.promotionservice.dto.request.LockPromotion;
import com.example.promotionservice.dto.request.PromotionFilter;
import com.example.promotionservice.dto.request.UpdatePromotion;
import com.example.promotionservice.entity.Promotion;

import java.util.List;

public interface PromotionService {
    Promotion create (CreatePromotion createPromotion);
    Promotion search(PromotionFilter promotionFilter);
    Boolean update (UpdatePromotion updatePromotion);
    Boolean lock(LockPromotion lockPromotion);
}
