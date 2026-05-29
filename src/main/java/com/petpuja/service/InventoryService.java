package com.petpuja.service;

import com.petpuja.dto.*;

import org.springframework.data.domain.Page;

import java.util.List;

public interface InventoryService {

    InventoryResponseDto createInventory(
            InventoryRequestDto dto);

    InventoryResponseDto getInventoryById(
            Long id);

    Page<InventoryResponseDto>
    getAllInventory(
            int page,
            int size,
            String sortBy,
            String direction);

    InventoryResponseDto updateInventory(
            Long id,
            InventoryRequestDto dto);

    void deleteInventory(
            Long id);

    InventoryResponseDto deductInventory(
            Long id,
            Integer quantity);

    List<InventoryResponseDto>
    getExpiringSoon(Integer days);

    DashboardResponse getDashboard();

    List<InventoryResponseDto> searchInventory(String column, String value);
}