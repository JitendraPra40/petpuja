package com.petpuja.dto;

import com.petpuja.enums.Category;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InventoryRequestDto(

        @NotBlank
        String itemName,

        @NotNull
        Category category,

        @PositiveOrZero
        Integer availableStock,

        @Positive
        Integer minimumStock,

        @NotBlank
        String unit,

        @Positive
        BigDecimal price,

        @NotBlank
        String batchNumber,

        @Future
        LocalDate expiryDate

) {}
