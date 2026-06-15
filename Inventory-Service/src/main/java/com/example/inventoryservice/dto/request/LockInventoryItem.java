package com.example.inventoryservice.dto.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LockInventoryItem {
    private String inventoryId;

    private Integer stock;
}
