package com.example.inventoryservice.service;

import com.example.inventoryservice.dto.request.*;
import com.example.inventoryservice.entity.Inventory;
import jakarta.transaction.Transactional;

import java.util.List;

public interface InventoryService {
    Inventory create (CreateInventoryDto createInventoryDto);
    Inventory findById(FindByIdInventoryDto findByIdInventoryDto);
    Inventory updateStock(UpdateInventoryDto updateInventoryDto);
    Inventory deleteById (FindByIdInventoryDto findByIdInventoryDto);
    List<Inventory> search(InventoryFilter inventoryFilter);
    Boolean lock(LockInventoryRequest lockInventoryRequest);

}
