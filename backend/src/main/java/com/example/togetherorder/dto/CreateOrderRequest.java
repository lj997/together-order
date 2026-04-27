package com.example.togetherorder.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateOrderRequest {
    @NotBlank(message = "餐厅名称不能为空")
    private String restaurantName;
    
    private String restaurantAddress;
    
    @NotBlank(message = "菜单类型不能为空")
    private String menuType;
    
    private String menuContent;
    
    private String menuImageUrl;
    
    @NotNull(message = "截止时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime deadline;
    
    @NotBlank(message = "发起人昵称不能为空")
    private String ownerNickname;
}
