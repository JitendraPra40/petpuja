package com.petpuja.dto;


import com.petpuja.enums.Category;
import com.petpuja.enums.StockStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InventoryResponseDto(

        Long inventoryId,

        String itemName,

        Category category,

        Integer availableStock,

        Integer minimumStock,

        String unit,

        BigDecimal price,

        StockStatus stockStatus,

        String batchNumber,

        LocalDate expiryDate,

        LocalDate receivedDate

) {}