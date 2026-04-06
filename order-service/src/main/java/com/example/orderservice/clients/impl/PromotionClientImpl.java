package com.example.orderservice.clients.impl;

import com.example.orderservice.clients.PromotionClient;
import com.example.orderservice.clients.dto.request.PromotionFilter;
import com.example.orderservice.clients.dto.request.PromotionUpdate;
import com.example.orderservice.clients.dto.respone.PromotionResponse;
import com.example.orderservice.common.BaseResponse;
import com.example.orderservice.exception.ApplicationException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;

@Component
@RequiredArgsConstructor
public class PromotionClientImpl implements PromotionClient {
    private final WebClient.Builder webClientBuilder;

    @Override
    public PromotionResponse search(PromotionFilter promotionFilter) {
        BaseResponse<PromotionResponse> response = webClientBuilder.build()
                .post()
                .uri("http://localhost:8083/api/v1/promotion/search")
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
    public PromotionResponse update(PromotionUpdate promotionUpdate) {
        BaseResponse<PromotionResponse> response = webClientBuilder.build()
                .post()
                .uri("http://localhost:8083/api/v1/promotion/update")
                .bodyValue(promotionUpdate)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<BaseResponse<PromotionResponse>>() {
                })
                .block();
        if (response == null){
            throw new ApplicationException("Call Promotion Service Failed");
        }
        return response.getData();
    }


}
