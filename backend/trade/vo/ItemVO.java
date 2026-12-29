package com.campus.trade.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品列表/详情返回对象：在商品表基础上补充分类名与卖家信息
 */
@Data
public class ItemVO {

    private Long id;

    private String title;

    private String description;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Long categoryId;

    private String categoryName;

    private String conditionLevel;

    private String coverImage;

    private String contact;

    private String campus;

    private String status;

    private Long sellerId;

    private String sellerNickname;

    private String sellerCollege;

    private Integer viewCount;

    private LocalDateTime createdAt;

    /** 当前登录人是否是卖家，前端据此显示"编辑/下架"按钮 */
    private Boolean mine;

    /** 该商品当前是否有进行中的订单 */
    private Boolean hasPendingOrder;
}
