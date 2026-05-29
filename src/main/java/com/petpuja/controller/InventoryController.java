package com.petpuja.controller;

import com.petpuja.dto.*;
import com.petpuja.response.ApiResponse;
import com.petpuja.service.InventoryHistoryService;
import com.petpuja.service.InventoryService;

import com.petpuja.service.impl.InventoryServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryServiceImpl service;
    private final InventoryHistoryService historyService;

    //Add items in to inventory
    @PostMapping
    public ResponseEntity<ApiResponse<?>>
    createInventory(
            @Valid
            @RequestBody
            InventoryRequestDto dto) {

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message(
                                "Inventory created")
                        .data(
                                service.createInventory(
                                        dto))
                        .build());
    }
    //get items by id of product
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>>
    getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .data(
                                service.getInventoryById(id))
                        .build());
    }

    //Get all items using paginatons and sorting
    @GetMapping
    public Page<InventoryResponseDto>
    getAll(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "itemName")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String direction) {

        return service.getAllInventory(
                page,
                size,
                sortBy,
                direction);
    }

    //Update item details
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>>
    updateInventory(
            @PathVariable Long id,
            @Valid
            @RequestBody
            InventoryRequestDto dto) {

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message(
                                "Inventory updated")
                        .data(
                                service.updateInventory(
                                        id,
                                        dto))
                        .build());
    }

    //Delete items by id
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>>
    deleteInventory(
            @PathVariable Long id) {

        service.deleteInventory(id);

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message(
                                "Inventory deleted")
                        .build());
    }

    //Get comparision table with current stock
    @GetMapping("/{id}/history")
    public ResponseEntity<ApiResponse<?>>
    getHistory(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .data(
                                historyService
                                        .getHistory(id))
                        .build());
    }

    //Items expiring in days
    @GetMapping("/expiring-soon")
    public ResponseEntity<ApiResponse<?>>
    getExpiringSoon(

            @RequestParam(
                    defaultValue = "7")
            Integer days) {

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .data(
                                service.getExpiringSoon(days))
                        .build());
    }

    //Get Low stock data
    @GetMapping("/low-stock")
    public List<InventoryResponseDto>
    getLowStockItems() {

        return service.getLowStockItems();
    }

    // Dynamic search by any column name
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<InventoryResponseDto>>> searchInventory(
            @RequestParam String column,
            @RequestParam String value) {

        return ResponseEntity.ok(
                ApiResponse.<List<InventoryResponseDto>>builder()
                        .success(true)
                        .message("Search results retrieved successfully")
                        .data(service.searchInventory(column, value))
                        .build()
        );
    }
}