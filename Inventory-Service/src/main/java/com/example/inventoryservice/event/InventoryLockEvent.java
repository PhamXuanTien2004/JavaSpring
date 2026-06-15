package com.example.inventoryservice.event;

import com.example.inventoryservice.entity.Inventory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InventoryLockEvent extends Inventory {
    private String orderId;
}
