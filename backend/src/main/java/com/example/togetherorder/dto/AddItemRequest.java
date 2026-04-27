package com.example.togetherorder.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AddItemRequest {
    @NotBlank(message = "昵称不能为空")
    private String nickname;
    
    @NotBlank(message = "菜品名称不能为空")
    private String itemName;
    
    @NotNull(message = "价格不能为空")
    private BigDecimal itemPrice;
    
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity;
}
