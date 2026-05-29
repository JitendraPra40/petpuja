package com.petpuja.controller;

import com.petpuja.dto.DashboardResponse;
import com.petpuja.response.ApiResponse;
import com.petpuja.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DashboardController {

    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {
        return ResponseEntity.ok(
                ApiResponse.<DashboardResponse>builder()
                        .success(true)
                        .message("Admin dashboard retrieved successfully")
                        .data(inventoryService.getDashboard())
                        .build()
        );
    }
}