package com.example.orderservice.clients;

import com.example.orderservice.clients.dto.request.ProductFilter;
import com.example.orderservice.clients.dto.response.ProductResponse;

import java.util.List;

public interface ProductClient {
    List<ProductResponse> search (ProductFilter productFilter);

}
