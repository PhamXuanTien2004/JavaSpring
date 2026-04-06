package com.example.orderservice.clients.impl;

import com.example.orderservice.clients.ProductClient;
import com.example.orderservice.clients.dto.request.ProductFilter;
import com.example.orderservice.clients.dto.respone.ProductResponse;
import com.example.orderservice.clients.dto.respone.ProductResponse;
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

    @Override
    public List<ProductResponse> search(ProductFilter productFilter){
        BaseResponse<List<ProductResponse>> response = webClientBuilder.build()
                .post()
                .uri("http://localhost:8081/api/v1/product/search")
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
}
