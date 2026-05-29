package com.petpuja.service;

import com.petpuja.enums.ActionType;
import com.petpuja.model.Inventory;
import com.petpuja.model.InventoryHistory;
import com.petpuja.repository.InventoryHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryHistoryService {

    private final InventoryHistoryRepository repository;

    public void saveHistory(
            Inventory inventory,
            Integer oldQty,
            Integer newQty,
            ActionType actionType,
            String remarks) {

        InventoryHistory history =
                InventoryHistory.builder()
                        .inventoryId(
                                inventory.getInventoryId())
                        .itemName(
                                inventory.getItemName())
                        .previousQuantity(oldQty)
                        .newQuantity(newQty)
                        .actionType(actionType)
                        .remarks(remarks)
                        .actionTime(
                                LocalDateTime.now())
                        .build();

        repository.save(history);
    }

    private final InventoryHistoryRepository
            historyRepository;

    public List<InventoryHistory> getHistory(
            Long inventoryId) {

        return historyRepository
                .findByInventoryIdOrderByActionTimeDesc(
                        inventoryId);
    }
}
