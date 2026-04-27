package com.example.togetherorder.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Restaurant {
    private Long id;
    private String name;
    private String address;
    private LocalDateTime createdAt;
}
