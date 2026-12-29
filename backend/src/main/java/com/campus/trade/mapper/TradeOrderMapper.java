package com.campus.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.dto.OrderQueryDTO;
import com.campus.trade.entity.TradeOrder;
import com.campus.trade.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TradeOrderMapper extends BaseMapper<TradeOrder> {

    /** 订单分页查询（我的购买 / 我的出售 / 管理端全部订单共用） */
    IPage<OrderVO> selectOrderPage(Page<OrderVO> page, @Param("q") OrderQueryDTO query);

    /** 订单详情 */
    OrderVO selectOrderDetail(@Param("id") Long id);

    /** 统计某商品进行中的订单数，删除商品前校验用 */
    long countPendingByItem(@Param("itemId") Long itemId);
}
