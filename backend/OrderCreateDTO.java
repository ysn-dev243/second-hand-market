package com.campus.trade.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 下单入参
 */
@Data
public class OrderCreateDTO {

    @NotNull(message = "请选择要购买的商品")
    private Long itemId;

    @Size(max = 255, message = "留言不能超过 255 个字符")
    private String remark;
}
