package com.example.orderservice.clients;

import com.example.orderservice.clients.dto.request.InventoryFilter;
import com.example.orderservice.clients.dto.request.LockInventoryRequest;
import com.example.orderservice.clients.dto.response.InventoryResponse;

import java.util.List;

public interface InventoryClient {
    List<InventoryResponse> search(InventoryFilter inventoryFilter);
    Boolean lock(LockInventoryRequest lockInventoryRequest);
}
