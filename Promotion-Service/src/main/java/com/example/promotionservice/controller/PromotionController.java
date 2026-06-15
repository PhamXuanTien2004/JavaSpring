package com.example.promotionservice.controller;

import com.example.promotionservice.common.BaseResponse;
import com.example.promotionservice.dto.request.CreatePromotion;
import com.example.promotionservice.dto.request.LockPromotion;
import com.example.promotionservice.dto.request.PromotionFilter;
import com.example.promotionservice.dto.request.UpdatePromotion;
import com.example.promotionservice.entity.Promotion;
import com.example.promotionservice.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/promotions")
public class PromotionController {
    private final PromotionService promotionService;

    @PostMapping("/create")
    public ResponseEntity<BaseResponse<Promotion>> create(@Valid @RequestBody CreatePromotion createPromotion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new BaseResponse<>(promotionService.create(createPromotion), "Created"));
    }

    @PostMapping("/search")
    public ResponseEntity<BaseResponse<Promotion>> search(@RequestBody PromotionFilter promotionFilter) {
        Promotion response = promotionService.search(promotionFilter);

        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(response, "Searched successfully"));
    }

    @PutMapping("/update")
    public ResponseEntity<BaseResponse<Boolean>> update(@Valid @RequestBody UpdatePromotion  updatePromotion) {
        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(promotionService.update(updatePromotion), "Updated successfully"));
    }

    @PutMapping("/lock")
    public ResponseEntity<BaseResponse<Boolean>> lock(@Valid @RequestBody LockPromotion lockPromotion){
        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(promotionService.lock(lockPromotion), "Locked"));
    }

}
