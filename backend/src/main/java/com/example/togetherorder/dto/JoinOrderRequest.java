package com.example.togetherorder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class JoinOrderRequest {
    @NotBlank(message = "昵称不能为空")
    private String nickname;
}
