package com.example.inventoryservice.controller;

import com.example.inventoryservice.common.BaseResponse;
import com.example.inventoryservice.dto.request.*;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/inventorys")
public class InventoryController {
    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<BaseResponse<Inventory>> create(@Valid @RequestBody CreateInventoryDto createProductDto){
        return ResponseEntity.status(HttpStatus.CREATED).body(new BaseResponse<>(inventoryService.create(createProductDto), "Created"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<Inventory>> findById(@PathVariable String id){
        FindByIdInventoryDto findByIdInventoryDto = new FindByIdInventoryDto(id);

        Inventory inventory = inventoryService.findById(findByIdInventoryDto);

        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(inventory, "Success"));
    }

    @PatchMapping("/update-price")
    public ResponseEntity<BaseResponse<Inventory>> updatePrice(@Valid @RequestBody UpdateInventoryDto updateInventoryDto){
        Inventory updatedInventory = inventoryService.updatePrice(updateInventoryDto);

        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(updatedPInventory, "Price updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<BaseResponse<Inventory>> deleteById(@PathVariable String id){
        FindByIdInventoryDto findByIdInventoryDto = new FindByIdInventoryDto(id);
        Inventory inventory = inventoryService.deleteById(findByIdInventoryDto);
        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(inventory, "Success"));
    }

    @PostMapping("/search")
    public ResponseEntity<BaseResponse<List<Inventory>>> search(@RequestBody InventoryFilter inventoryFilter) {
        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(inventoryService.search(inventoryFilter), "Success"));

    }

    @PutMapping("/lock")
    public ResponseEntity<BaseResponse<Boolean>> lock(@Valid @RequestBody LockInventoryRequest lockInventoryRequest){
        return ResponseEntity.status(HttpStatus.OK).body(new BaseResponse<>(inventoryService.lock(lockInventoryRequest), "Locked"));
    }

}
