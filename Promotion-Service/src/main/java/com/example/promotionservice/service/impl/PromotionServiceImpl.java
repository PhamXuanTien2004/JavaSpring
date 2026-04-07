package com.example.promotionservice.service.impl;

import com.example.promotionservice.dto.request.CreatePromotion;
import com.example.promotionservice.dto.request.PromotionFilter;
import com.example.promotionservice.dto.request.UpdatePromotion;
import com.example.promotionservice.entity.Promotion;
import com.example.promotionservice.mapper.PromotionMapper;
import com.example.promotionservice.repository.PromotionRepository;
import com.example.promotionservice.service.PromotionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {
    private final PromotionRepository promotionRepository;
    private final PromotionMapper promotionMapper;

    @Override
    @Transactional
    public Promotion create(CreatePromotion createPromotion) {
        Promotion promotion = promotionMapper.fromCreate(createPromotion);
        promotion.setIsDeleted(false);

        if(promotion.getDiscountType() == null){
            throw new RuntimeException("Discount type cannot be null");
        }

        String typeStr = promotion.getDiscountType().name().toUpperCase();

        if (typeStr.equals("PERCENT")) {
            promotion.setDiscountValue(20);
        } else if (typeStr.equals("AMOUNT")) {
            promotion.setDiscountValue(10);
        } else {
            throw new RuntimeException("Invalid discount type");
        }

        return promotionRepository.save(promotion);
    }

    @Override
    public Promotion search(PromotionFilter promotionFilter) {

        Promotion promotion = promotionRepository.findByCode(promotionFilter.getCode());
        if(promotion == null){
            throw new RuntimeException("Promotion not found");
        }

        return promotionMapper.filter(promotion);
    }

    @Override
    public Boolean update(UpdatePromotion updatePromotion) {
        Promotion entity = promotionRepository.findByCode(updatePromotion.getCode());
        if(entity == null){
            throw new RuntimeException("Promotion not found");
        }
        Integer usageLimitNow = entity.getUsageLimit() - 1;
        if(usageLimitNow < 0){
            throw new RuntimeException("Usage limit cannot be negative");
        }
        entity.setUsageLimit(usageLimitNow);
        promotionRepository.save(entity);;
        return true;
    }


}
