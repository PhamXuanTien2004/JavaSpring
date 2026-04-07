package com.example.orderservice.clients.impl;

import com.example.orderservice.clients.ProductClient;
import com.example.orderservice.clients.dto.request.LockProductRequest;
import com.example.orderservice.clients.dto.request.ProductFilter;
import com.example.orderservice.clients.dto.respone.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import com.example.orderservice.common.BaseResponse;
import com.example.orderservice.exception.ApplicationException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductClientImpl implements ProductClient {
    private final WebClient.Builder webClientBuilder;

    @Value("${client.product.uri}")
    private String productUri;

    @Override
    public List<ProductResponse> search(ProductFilter productFilter){
        BaseResponse<List<ProductResponse>> response = webClientBuilder.build()
                .post()
                .uri(productUri + "/search")
                .bodyValue(productFilter)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<BaseResponse<List<ProductResponse>>>() {
                })
                .block();
        if (response == null){
            throw new ApplicationException("Call product service failed");
        }
        return response.getData();
    }

    @Override
    public Boolean lock(LockProductRequest lockProductRequest) {
        BaseResponse<Boolean> response = webClientBuilder.build()
                .put()
                .uri(productUri+"/lock")
                .bodyValue(lockProductRequest)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<BaseResponse<Boolean>>() {
                })
                .block();
        if (response == null){
            throw new ApplicationException("Call product service failed");
        }
        return response.getData();
    }


}
