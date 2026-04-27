package com.example.togetherorder.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderItem {
    private Long id;
    private Long orderId;
    private Long participantId;
    private String itemName;
    private BigDecimal itemPrice;
    private Integer quantity;
    private LocalDateTime createdAt;
    
    private String nickname;
}
