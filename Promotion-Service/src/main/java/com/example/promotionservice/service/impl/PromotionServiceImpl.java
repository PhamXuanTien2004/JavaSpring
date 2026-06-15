package com.example.promotionservice.service.impl;

import com.example.promotionservice.dto.request.CreatePromotion;
import com.example.promotionservice.dto.request.LockPromotion;
import com.example.promotionservice.dto.request.PromotionFilter;
import com.example.promotionservice.dto.request.UpdatePromotion;
import com.example.promotionservice.entity.Promotion;
import com.example.promotionservice.exception.ApplicationException;
import com.example.promotionservice.mapper.PromotionMapper;
import com.example.promotionservice.repository.PromotionRepository;
import com.example.promotionservice.service.PromotionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {
    private final PromotionRepository promotionRepository;
    private final PromotionMapper promotionMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedissonClient redissonClient;


    @Override
    @Transactional
    public Promotion create(CreatePromotion createPromotion) {
        Promotion promotion = promotionMapper.fromCreate(createPromotion);
        promotion.setIsDeleted(false);

        if(promotion.getDiscountType() == null){
            throw new ApplicationException("Discount type cannot be null");
        }

        String typeStr = promotion.getDiscountType().name().toUpperCase();

        if (typeStr.equals("PERCENT")) {
            promotion.setDiscountValue(20);
        } else if (typeStr.equals("AMOUNT")) {
            promotion.setDiscountValue(10);
        } else {
            throw new ApplicationException("Invalid discount type");
        }

        return promotionRepository.save(promotion);
    }

    @Override
    public Promotion search(PromotionFilter promotionFilter) {
        Promotion promotion = promotionRepository.findByCode(promotionFilter.getCode());
        if (promotion == null) {
            throw new ApplicationException("Mã khuyến mãi không tồn tại");
        }

        if (Boolean.TRUE.equals(promotion.getIsDeleted())) {
            throw new ApplicationException("Mã khuyến mãi này đã bị xóa");
        }

        return promotion;
    }

    @Override
    @Transactional
    public Boolean update(UpdatePromotion updatePromotion) {
        Promotion entity = promotionRepository.findByCode(updatePromotion.getCode());
        if(entity == null){
            throw new ApplicationException("Promotion not found");
        }
        Integer usageLimitNow = entity.getUsageLimit() - 1;
        if(usageLimitNow < 0){
            throw new ApplicationException("Usage limit cannot be negative");
        }
        entity.setUsageLimit(usageLimitNow);
        promotionRepository.save(entity);;
        return true;
    }

    @Override
    @Transactional
    @SneakyThrows({JsonProcessingException.class, InterruptedException.class})
    public Boolean lock(LockPromotion request) {

        String lockKey = "lock:promotion:product:" + request.getCode();
        RLock lock = redissonClient.getLock(lockKey);


        boolean isLocked = lock.tryLock(10, 20, TimeUnit.SECONDS);

        if (!isLocked) {
            log.error("Hệ thống bận, không thể lấy lock cho promotion: {}", request.getCode());
            throw new ApplicationException("Hệ thống đang bận, vui lòng thử lại sau");
        }

        try {
            String orderRedisKey = "promotion-lock:order:" + request.getOrderId();
            if (Boolean.TRUE.equals(redisTemplate.hasKey(orderRedisKey))) {
                log.info("Order {} already processed", request.getOrderId());
                return true;
            }

            Promotion promotion = promotionRepository.findByCode(request.getCode());
            if (promotion == null) {
                throw new ApplicationException("Promotion not found");
            }

            if (promotion.getUsageLimit() <= 0) {
                throw new ApplicationException("Promotion out of stock");
            }

            promotion.setUsageLimit(promotion.getUsageLimit() - 1);
            promotionRepository.save(promotion);

            redisTemplate.opsForValue().set(orderRedisKey, "LOCKED", Duration.ofMinutes(30));

            Map<String, Object> updateEvent = new HashMap<>();
            updateEvent.put("orderId", request.getOrderId());
            updateEvent.put("status", "PROMOTION_APPLIED");
            updateEvent.put("code", request.getCode());

            String message = objectMapper.writeValueAsString(updateEvent);
            kafkaTemplate.send("order_update", message);

            log.info("Success lock promotion {} for order {}. Message sent to order_update",
                    request.getCode(), request.getOrderId());

            return true;

        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
