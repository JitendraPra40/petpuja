package com.petpuja.service.impl;

import com.petpuja.dto.*;
import com.petpuja.model.Inventory;
import com.petpuja.enums.StockStatus;
import com.petpuja.exception.*;
import com.petpuja.mapper.InventoryMapper;
import com.petpuja.repository.InventoryRepository;
import com.petpuja.service.InventoryService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryServiceImpl
        implements InventoryService {

    private final InventoryRepository repository;

    @Override
    public InventoryResponseDto createInventory(
            InventoryRequestDto dto) {

        Inventory inventory =
                InventoryMapper.toEntity(dto);

        inventory.setStockStatus(
                InventoryMapper.calculateStatus(
                        inventory.getAvailableStock(),
                        inventory.getMinimumStock()));

        inventory.setReceivedDate(
                java.time.LocalDate.now());

        return InventoryMapper.toResponse(
                repository.save(inventory));
    }

    @Override
    public InventoryResponseDto getInventoryById(
            Long id) {

        Inventory inventory =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Inventory not found"));

        return InventoryMapper.toResponse(
                inventory);
    }

    @Override
    public Page<InventoryResponseDto>
    getAllInventory(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        sort);

        return repository.findAll(pageable)
                .map(InventoryMapper::toResponse);
    }

    @Override
    public InventoryResponseDto updateInventory(
            Long id,
            InventoryRequestDto dto) {

        Inventory inventory =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Inventory not found"));

        inventory.setItemName(dto.itemName());
        inventory.setCategory(dto.category());
        inventory.setAvailableStock(
                dto.availableStock());
        inventory.setMinimumStock(
                dto.minimumStock());
        inventory.setUnit(dto.unit());
        inventory.setPrice(dto.price());

        inventory.setStockStatus(
                InventoryMapper.calculateStatus(
                        dto.availableStock(),
                        dto.minimumStock()));

        return InventoryMapper.toResponse(
                repository.save(inventory));
    }

    @Override
    public void deleteInventory(Long id) {

        Inventory inventory =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Inventory not found"));

        inventory.setDeleted(true);

        repository.save(inventory);
    }

    @Override
    public InventoryResponseDto deductInventory(
            Long id,
            Integer quantity) {

        Inventory inventory =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Inventory not found"));

        if (inventory.getAvailableStock()
                < quantity) {

            throw new BadRequestException(
                    "Insufficient stock");
        }

        inventory.setAvailableStock(
                inventory.getAvailableStock()
                        - quantity);

        inventory.setStockStatus(
                InventoryMapper.calculateStatus(
                        inventory.getAvailableStock(),
                        inventory.getMinimumStock()));

        return InventoryMapper.toResponse(
                repository.save(inventory));
    }

    @Transactional
    public void deductForOrder(
            String itemName,
            Integer quantity) {

        List<Inventory> batches =
                repository.findByItemNameOrderByExpiryDateAsc(
                        itemName);

        int remaining = quantity;

        for (Inventory batch : batches) {

            if (remaining == 0)
                break;

            int stock =
                    batch.getAvailableStock();

            int deducted =
                    Math.min(stock, remaining);

            batch.setAvailableStock(
                    stock - deducted);

            remaining -= deducted;

            updateStockStatus(batch);

            repository.save(batch);
        }

        if (remaining > 0) {

            throw new BadRequestException(
                    "Insufficient inventory");
        }
    }

    public List<InventoryResponseDto>
    getLowStockItems() {

        return repository.findLowStockItems()
                .stream()
                .map(
                        InventoryMapper::toResponse)
                .toList();
    }

    @Override
    public DashboardResponse getDashboard() {

        return new DashboardResponse(

                repository.count(),

                repository.countByStockStatus(
                        StockStatus.LOW_STOCK),

                repository.countByStockStatus(
                        StockStatus.OUT_OF_STOCK),

                repository.countByStockStatus(
                        StockStatus.EXPIRED),

                repository.findExpiringSoon(
                                LocalDate.now(),
                                LocalDate.now()
                                        .plusDays(7))
                        .stream()
                        .count()
        );
    }

    @Override
    public List<InventoryResponseDto>
    getExpiringSoon(Integer days) {

        LocalDate today = LocalDate.now();

        return repository
                .findExpiringSoon(
                        today,
                        today.plusDays(days))
                .stream()
                .map(
                        InventoryMapper::toResponse)
                .toList();
    }

    private void updateStockStatus(
            Inventory inventory) {

        if (inventory.getAvailableStock() <= 0) {

            inventory.setStockStatus(
                    StockStatus.OUT_OF_STOCK);

        } else if (inventory.getAvailableStock()
                <= inventory.getMinimumStock()) {

            inventory.setStockStatus(
                    StockStatus.LOW_STOCK);

        } else {

            inventory.setStockStatus(
                    StockStatus.IN_STOCK);
        }
    }

    @Override
    public List<InventoryResponseDto> searchInventory(String column, String value) {
        Specification<Inventory> spec = (root, query, cb) -> {
            Predicate activePredicate = cb.equal(root.get("deleted"), false);

            if (column == null || value == null || value.trim().isEmpty()) {
                return activePredicate;
            }

            try {
                java.lang.reflect.Field field = Inventory.class.getDeclaredField(column);
                Class<?> type = field.getType();

                Predicate searchPredicate;
                if (type.equals(String.class)) {
                    searchPredicate = cb.like(cb.lower(root.get(column)), "%" + value.toLowerCase() + "%");
                } else if (type.equals(Integer.class)) {
                    searchPredicate = cb.equal(root.get(column), Integer.parseInt(value));
                } else if (type.equals(Long.class)) {
                    searchPredicate = cb.equal(root.get(column), Long.parseLong(value));
                } else if (type.equals(java.math.BigDecimal.class)) {
                    searchPredicate = cb.equal(root.get(column), new java.math.BigDecimal(value));
                } else if (type.isEnum()) {
                    Class<Enum> enumType = (Class<Enum>) type;
                    searchPredicate = cb.equal(root.get(column), Enum.valueOf(enumType, value.toUpperCase()));
                } else if (type.equals(LocalDate.class)) {
                    searchPredicate = cb.equal(root.get(column), LocalDate.parse(value));
                } else if (type.equals(Boolean.class)) {
                    searchPredicate = cb.equal(root.get(column), Boolean.parseBoolean(value));
                } else {
                    return activePredicate;
                }

                if ("deleted".equalsIgnoreCase(column)) {
                    return searchPredicate;
                }

                return cb.and(activePredicate, searchPredicate);

            } catch (NoSuchFieldException e) {
                throw new BadRequestException("Invalid column name: " + column);
            } catch (Exception e) {
                throw new BadRequestException("Invalid value '" + value + "' for column '" + column + "'");
            }
        };

        return repository.findAll(spec).stream()
                .map(InventoryMapper::toResponse)
                .toList();
    }
}
