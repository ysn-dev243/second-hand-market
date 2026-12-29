package com.campus.trade.vo;

import lombok.Data;

/**
 * 分类维度统计：前端柱状图展示各分类在售/已售数量
 */
@Data
public class CategoryStatVO {

    private Long categoryId;

    private String categoryName;

    private Long onSaleCount;

    private Long soldCount;
}
