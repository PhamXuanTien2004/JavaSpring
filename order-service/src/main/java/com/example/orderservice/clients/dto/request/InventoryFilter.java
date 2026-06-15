package com.example.orderservice.clients.dto.request;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryFilter {
    private List<String> ids;
}
