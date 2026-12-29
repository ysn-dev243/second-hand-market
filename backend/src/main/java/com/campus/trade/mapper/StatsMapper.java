package com.campus.trade.mapper;

import com.campus.trade.vo.MyStatsVO;
import com.campus.trade.vo.StatsOverviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 统计专用 Mapper：只读汇总查询，不继承 BaseMapper
 */
@Mapper
public interface StatsMapper {

    /**
     * 平台概览：用标量子查询一次取回所有汇总数，避免前端发多次请求
     */
    @Select("""
            SELECT
              (SELECT COUNT(*) FROM item WHERE deleted = 0)                                 AS itemTotal,
              (SELECT COUNT(*) FROM item WHERE deleted = 0 AND status = 'ON_SALE')          AS onSaleCount,
              (SELECT COUNT(*) FROM item WHERE deleted = 0 AND status = 'RESERVED')         AS reservedCount,
              (SELECT COUNT(*) FROM item WHERE deleted = 0 AND status = 'SOLD')             AS soldCount,
              (SELECT COUNT(*) FROM item WHERE deleted = 0 AND status = 'OFF_SHELF')        AS offShelfCount,
              (SELECT COUNT(*) FROM trade_order WHERE deleted = 0)                          AS orderTotal,
              (SELECT COUNT(*) FROM trade_order WHERE deleted = 0 AND status = 'COMPLETED') AS completedOrderCount,
              (SELECT COUNT(*) FROM trade_order WHERE deleted = 0 AND status = 'PENDING')   AS pendingOrderCount,
              (SELECT COUNT(*) FROM trade_order WHERE deleted = 0 AND status = 'CANCELLED') AS cancelledOrderCount,
              (SELECT IFNULL(SUM(amount), 0) FROM trade_order WHERE deleted = 0 AND status = 'COMPLETED') AS tradeAmount,
              (SELECT COUNT(*) FROM sys_user WHERE deleted = 0 AND role = 'USER')           AS userCount
            """)
    StatsOverviewVO selectOverview();

    /**
     * 个人统计：我的发布、我的成交、我买到的
     */
    @Select("""
            SELECT
              (SELECT COUNT(*) FROM item WHERE deleted = 0 AND seller_id = #{userId})                        AS myItemTotal,
              (SELECT COUNT(*) FROM item WHERE deleted = 0 AND seller_id = #{userId} AND status = 'ON_SALE') AS myOnSaleCount,
              (SELECT COUNT(*) FROM item WHERE deleted = 0 AND seller_id = #{userId} AND status = 'SOLD')    AS mySoldCount,
              (SELECT COUNT(*) FROM trade_order WHERE deleted = 0 AND seller_id = #{userId} AND status = 'PENDING')     AS pendingConfirmCount,
              (SELECT COUNT(*) FROM trade_order WHERE deleted = 0 AND buyer_id = #{userId} AND status <> 'CANCELLED')   AS myBoughtCount,
              (SELECT IFNULL(SUM(amount), 0) FROM trade_order WHERE deleted = 0 AND seller_id = #{userId} AND status = 'COMPLETED') AS mySoldAmount
            """)
    MyStatsVO selectMyStats(@Param("userId") Long userId);
}
