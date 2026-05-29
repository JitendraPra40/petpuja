package com.petpuja.model;

import com.petpuja.enums.ActionType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_history")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long historyId;

    private Long inventoryId;

    private String itemName;

    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    private Integer previousQuantity;

    private Integer newQuantity;

    private String remarks;

    private LocalDateTime actionTime;
}
