package com.campus.trade.dto;

import lombok.Data;

/**
 * 订单查询条件
 */
@Data
public class OrderQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /** 我的购买 */
    private Long buyerId;

    /** 我的出售 */
    private Long sellerId;

    /** PENDING / COMPLETED / CANCELLED */
    private String status;

    /** 订单号或商品标题 */
    private String keyword;
}
