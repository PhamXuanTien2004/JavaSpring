package com.example.orderservice.clients.impl;

import com.example.orderservice.clients.PromotionClient;
import com.example.orderservice.clients.dto.request.LockPromotionRequest;
import com.example.orderservice.clients.dto.request.PromotionFilter;
import com.example.orderservice.clients.dto.response.PromotionResponse;
import com.example.orderservice.common.BaseResponse;
import com.example.orderservice.exception.ApplicationException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class PromotionClientImpl implements PromotionClient {
    private final WebClient.Builder webClientBuilder;

    @Value("${client.promotion.uri}")
    private String promotionUri;

    @Override
    public PromotionResponse search(PromotionFilter promotionFilter) {
        BaseResponse<PromotionResponse> response = webClientBuilder.build()
                .post()
                .uri(promotionUri+"/search")
                .bodyValue(promotionFilter)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<BaseResponse<PromotionResponse>>() {
                })
                .block();
        if (response == null){
            throw new ApplicationException("Call Promotion Service Failed");
        }
        return response.getData();
    }

    @Override
    public Boolean lock(LockPromotionRequest  lockPromotionRequest) {
        BaseResponse<Boolean> response = webClientBuilder.build()
                .put()
                .uri(promotionUri+"/lock")
                .bodyValue(lockPromotionRequest)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<BaseResponse<Boolean>>() {
                })
                .block();
        if (response == null){
            throw new ApplicationException("Call Promotion Service Failed");
        }
        return response.getData();
    }


}
