package com.campus.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.dto.ItemQueryDTO;
import com.campus.trade.entity.Item;
import com.campus.trade.vo.ItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ItemMapper extends BaseMapper<Item> {

    /** 商品分页查询（多条件 + 关联分类、卖家） */
    IPage<ItemVO> selectItemPage(Page<ItemVO> page, @Param("q") ItemQueryDTO query);

    /** 商品详情（含分类名、卖家信息） */
    ItemVO selectItemDetail(@Param("id") Long id);

    /**
     * 原子占位：只有当前状态仍是"在售"才能改成"已预订"。
     * 并发下两人同时下单只有一个能更新成功（影响行数 1），另一个得到 0 行。
     */
    int reserveItem(@Param("id") Long id);

    /** 带前置状态条件的更新，用于状态机流转（如 RESERVED -> SOLD） */
    int updateStatus(@Param("id") Long id,
                     @Param("fromStatus") String fromStatus,
                     @Param("toStatus") String toStatus);
}
