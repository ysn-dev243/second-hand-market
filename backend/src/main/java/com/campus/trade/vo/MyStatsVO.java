package com.campus.trade.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 个人中心统计：我的发布 / 我的订单
 */
@Data
public class MyStatsVO {

    private Long myItemTotal;

    private Long myOnSaleCount;

    private Long mySoldCount;

    /** 待我确认（我是卖家，订单待确认） */
    private Long pendingConfirmCount;

    /** 我买到的订单数（不含已取消） */
    private Long myBoughtCount;

    /** 我已卖出（已完成订单金额合计） */
    private BigDecimal mySoldAmount;
}
