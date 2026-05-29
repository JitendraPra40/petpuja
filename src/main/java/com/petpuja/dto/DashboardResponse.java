package com.petpuja.dto;

public record DashboardResponse(

        Long totalItems,

        Long lowStock,

        Long outOfStock,

        Long expiredItems,

        Long expiringSoon
) {
}