package com.campus.trade.service;

import com.campus.trade.common.PageResult;
import com.campus.trade.dto.ItemQueryDTO;
import com.campus.trade.dto.ItemSaveDTO;
import com.campus.trade.vo.ItemVO;

public interface ItemService {

    /** 商品分页查询（分类 + 关键词 + 价格区间 + 排序） */
    PageResult<ItemVO> page(ItemQueryDTO query);

    /** 商品详情，浏览量 +1 */
    ItemVO detail(Long id);

    /** 发布商品 */
    Long create(ItemSaveDTO dto);

    /** 编辑商品（仅本人，且在售/已下架状态） */
    void update(Long id, ItemSaveDTO dto);

    /** 删除商品（逻辑删除，有进行中订单时禁止） */
    void delete(Long id);

    /** 下架（在售 -> 已下架） */
    void offShelf(Long id);

    /** 重新上架（已下架 -> 在售） */
    void onShelf(Long id);

    /** 我的发布 */
    PageResult<ItemVO> mine(ItemQueryDTO query);

    /** 管理端强制下架任意商品 */
    void adminOffShelf(Long id);
}
