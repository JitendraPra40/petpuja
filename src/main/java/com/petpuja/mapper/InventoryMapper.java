package com.petpuja.mapper;

import com.petpuja.dto.*;
import com.petpuja.model.Inventory;
import com.petpuja.enums.StockStatus;

public class InventoryMapper {

    private InventoryMapper() {
    }

    public static Inventory toEntity(
            InventoryRequestDto dto) {

        return Inventory.builder()
                .itemName(dto.itemName())
                .category(dto.category())
                .availableStock(dto.availableStock())
                .minimumStock(dto.minimumStock())
                .unit(dto.unit())
                .price(dto.price())
                .batchNumber(dto.batchNumber())
                .expiryDate(dto.expiryDate())
                .build();
    }

    public static InventoryResponseDto toResponse(
            Inventory inventory) {

        return new InventoryResponseDto(
                inventory.getInventoryId(),
                inventory.getItemName(),
                inventory.getCategory(),
                inventory.getAvailableStock(),
                inventory.getMinimumStock(),
                inventory.getUnit(),
                inventory.getPrice(),
                inventory.getStockStatus(),
                inventory.getBatchNumber(),
                inventory.getExpiryDate(),
                inventory.getReceivedDate()
        );
    }

    public static StockStatus calculateStatus(
            Integer stock,
            Integer minimum) {

        if (stock <= 0)
            return StockStatus.OUT_OF_STOCK;

        if (stock <= minimum)
            return StockStatus.LOW_STOCK;

        return StockStatus.IN_STOCK;
    }
}
