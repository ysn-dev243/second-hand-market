package com.campus.trade.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 二手商品实体
 */
@Data
@TableName("item")
public class Item {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String description;

    /** 售价，金额统一 BigDecimal，禁止 double */
    private BigDecimal price;

    private BigDecimal originalPrice;

    private Long categoryId;

    /** NEW 全新 / LIKE_NEW 九成新 / GOOD 八成新 / FAIR 七成新及以下 */
    private String conditionLevel;

    private String coverImage;

    private String contact;

    private String campus;

    /** ON_SALE 在售 / RESERVED 已预订 / SOLD 已售出 / OFF_SHELF 已下架 */
    private String status;

    private Long sellerId;

    private Integer viewCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
