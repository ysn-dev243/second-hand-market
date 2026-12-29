package com.campus.trade.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 平台概览统计：首页与管理端仪表盘使用
 */
@Data
public class StatsOverviewVO {

    private Long itemTotal;

    private Long onSaleCount;

    private Long reservedCount;

    private Long soldCount;

    private Long offShelfCount;

    private Long orderTotal;

    private Long completedOrderCount;

    private Long pendingOrderCount;

    private Long cancelledOrderCount;

    /** 已完成订单成交总额 */
    private BigDecimal tradeAmount;

    /** 注册用户数（不含管理员） */
    private Long userCount;
}
