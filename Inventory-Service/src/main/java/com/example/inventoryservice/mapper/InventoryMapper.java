
package com.example.inventoryservice.mapper;

import com.example.inventoryservice.dto.request.CreateInventoryDto;
import com.example.inventoryservice.dto.request.LockInventoryRequest;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.event.InventoryLockEvent;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InventoryMapper {
    Inventory fromCreate (CreateInventoryDto createInventoryDto);
    InventoryLockEvent toEvent(LockInventoryRequest  lockInventoryRequest);
}