package com.petpuja.scheduler;

import com.petpuja.enums.StockStatus;
import com.petpuja.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@EnableScheduling
public class ExpiryScheduler {

    private final InventoryRepository repository;

    @Scheduled(cron = "0 0 1 * * ?")
    public void checkExpiredItems() {

        repository.findAll()
                .stream()
                .filter(item ->
                        item.getExpiryDate() != null
                                &&
                                item.getExpiryDate()
                                        .isBefore(
                                                LocalDate.now()))
                .forEach(item -> {

                    item.setStockStatus(
                            StockStatus.EXPIRED);

                    repository.save(item);
                });
    }
}
