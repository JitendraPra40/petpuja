package com.petpuja.repository;

import com.petpuja.model.InventoryHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryHistoryRepository
        extends JpaRepository<InventoryHistory, Long> {

    List<InventoryHistory>
    findByInventoryIdOrderByActionTimeDesc(
            Long inventoryId);
}