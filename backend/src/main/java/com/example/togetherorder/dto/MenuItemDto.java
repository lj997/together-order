package com.example.togetherorder.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MenuItemDto {
    private String name;
    private BigDecimal price;
    
    public MenuItemDto(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }
}
