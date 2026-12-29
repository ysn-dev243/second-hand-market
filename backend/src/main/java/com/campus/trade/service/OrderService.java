package com.campus.trade.service;

import com.campus.trade.common.PageResult;
import com.campus.trade.dto.OrderCreateDTO;
import com.campus.trade.dto.OrderQueryDTO;
import com.campus.trade.vo.OrderVO;

public interface OrderService {

    /** 下单：生成订单并把商品改为"已预订" */
    OrderVO create(OrderCreateDTO dto);

    /** 卖家确认交易完成 */
    void complete(Long orderId);

    /** 买家或卖家取消订单 */
    void cancel(Long orderId);

    /** 我买到的 */
    PageResult<OrderVO> purchases(OrderQueryDTO query);

    /** 我卖出的 */
    PageResult<OrderVO> sales(OrderQueryDTO query);

    /** 订单详情（仅买卖双方或管理员可看） */
    OrderVO detail(Long orderId);

    /** 管理端查看全部订单 */
    PageResult<OrderVO> all(OrderQueryDTO query);
}
