package com.campus.trade.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 发布 / 编辑商品入参
 */
@Data
public class ItemSaveDTO {

    @NotBlank(message = "请输入商品标题")
    @Size(max = 100, message = "标题不能超过 100 个字符")
    private String title;

    @Size(max = 1000, message = "描述不能超过 1000 个字符")
    private String description;

    @NotNull(message = "请输入售价")
    @DecimalMin(value = "0.01", message = "售价必须大于 0")
    private BigDecimal price;

    @DecimalMin(value = "0", message = "原价不能为负数")
    private BigDecimal originalPrice;

    @NotNull(message = "请选择分类")
    private Long categoryId;

    @NotBlank(message = "请选择成色")
    private String conditionLevel;

    @Size(max = 255, message = "图片地址过长")
    private String coverImage;

    @Size(max = 100, message = "联系方式不能超过 100 个字符")
    private String contact;

    @Size(max = 50, message = "交易地点不能超过 50 个字符")
    private String campus;
}
