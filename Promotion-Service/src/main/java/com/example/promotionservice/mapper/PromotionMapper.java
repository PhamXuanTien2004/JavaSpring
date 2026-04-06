package com.example.promotionservice.mapper;

import com.example.promotionservice.dto.request.CreatePromotion;
import com.example.promotionservice.entity.Promotion;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface PromotionMapper {
    Promotion fromCreate(CreatePromotion createPromotion);
    Promotion filter(Promotion promotion);
}
