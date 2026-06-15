package com.example.orderservice.clients.impl;

import com.example.orderservice.clients.InventoryClient;
import com.example.orderservice.clients.dto.request.InventoryFilter;
import com.example.orderservice.clients.dto.request.LockInventoryRequest;
import com.example.orderservice.clients.dto.request.LockPromotionRequest;
import com.example.orderservice.clients.dto.request.PromotionFilter;
import com.example.orderservice.clients.dto.response.InventoryResponse;
import com.example.orderservice.clients.dto.response.ProductResponse;
import com.example.orderservice.clients.dto.response.PromotionResponse;
import com.example.orderservice.common.BaseResponse;
import com.example.orderservice.exception.ApplicationException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InventoryClientImpl implements InventoryClient {
    private final WebClient.Builder webClientBuilder;

    @Value("${client.inventory.uri}")
    private String inventoryUri;

    @Override
    public List<InventoryResponse> search(InventoryFilter inventoryFilter) {
        BaseResponse<List<InventoryResponse>> response = webClientBuilder.build()
                .post()
                .uri(inventoryUri+"/search")
                .bodyValue(inventoryFilter)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<BaseResponse<List<InventoryResponse>>>() {})
                .block();

        if (response == null || response.getData() == null){
            throw new ApplicationException("Call Inventory Service Failed");
        }

        return response.getData(); // Bây giờ getData() sẽ trả về List<InventoryResponse>
    }

    @Override
    public Boolean lock(LockInventoryRequest lockInventoryRequest) {
        BaseResponse<Boolean> response = webClientBuilder.build()
                .put()
                .uri(inventoryUri+"/lock")
                .bodyValue(lockInventoryRequest)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<BaseResponse<Boolean>>() {
                })
                .block();
        if (response == null){
            throw new ApplicationException("Call Inventory Service Failed");
        }
        return response.getData();
    }


}
