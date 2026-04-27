package com.example.togetherorder.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Order {
    private Long id;
    private String restaurantName;
    private String restaurantAddress;
    private String menuType;
    private String menuContent;
    private String menuImageUrl;
    private LocalDateTime deadline;
    private String status;
    private String ownerNickname;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
