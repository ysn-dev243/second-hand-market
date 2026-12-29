package com.campus.trade.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品查询条件（GET 参数直接绑定）
 */
@Data
public class ItemQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 12;

    /** 关键词：模糊匹配标题或描述 */
    private String keyword;

    private Long categoryId;

    /** ON_SALE / RESERVED / SOLD / OFF_SHELF，为空表示全部 */
    private String status;

    /** 卖家筛选，我的发布页面由后端强制赋值 */
    private Long sellerId;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    /** latest 最新发布（默认）/ priceAsc / priceDesc */
    private String sort = "latest";
}
