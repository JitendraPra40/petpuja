package com.petpuja.repository;

import com.petpuja.enums.Category;
import com.petpuja.model.Inventory;
import com.petpuja.enums.StockStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InventoryRepository
        extends JpaRepository<Inventory, Long>,
        JpaSpecificationExecutor<Inventory> {

    List<Inventory> findByCategory(Category category);

    List<Inventory> findByStockStatus(StockStatus status);

    List<Inventory> findByItemNameContainingIgnoreCase(
            String itemName);

    List<Inventory> findByExpiryDateBefore(
            LocalDate expiryDate);

    List<Inventory> findByItemNameOrderByExpiryDateAsc(
            String itemName);


    @Query("""
       SELECT i
       FROM Inventory i
       WHERE i.expiryDate
       BETWEEN :today
       AND :futureDate
       """)
    List<Inventory> findExpiringSoon(
            LocalDate today,
            LocalDate futureDate);


    @Query("""
       SELECT i
       FROM Inventory i
       WHERE i.availableStock
       <= i.minimumStock
       """)
    List<Inventory> findLowStockItems();

    // Dashboard Counts
    Long countByStockStatus(
            StockStatus stockStatus);

}