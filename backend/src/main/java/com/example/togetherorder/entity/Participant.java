package com.example.togetherorder.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Participant {
    private Long id;
    private Long orderId;
    private String nickname;
    private LocalDateTime joinedAt;
}
