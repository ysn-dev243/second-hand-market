package com.campus.trade.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单列表返回对象：补充商品封面与买卖双方昵称
 */
@Data
public class OrderVO {

    private Long id;

    private String orderNo;

    private Long itemId;

    private String itemTitle;

    private BigDecimal itemPrice;

    private BigDecimal amount;

    private String status;

    private String remark;

    private String coverImage;

    private Long sellerId;

    private String sellerNickname;

    private Long buyerId;

    private String buyerNickname;

    private LocalDateTime finishedAt;

    private LocalDateTime createdAt;
}
