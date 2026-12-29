package com.campus.trade.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.common.BusinessException;
import com.campus.trade.common.PageResult;
import com.campus.trade.dto.ItemQueryDTO;
import com.campus.trade.dto.ItemSaveDTO;
import com.campus.trade.entity.Item;
import com.campus.trade.mapper.CategoryMapper;
import com.campus.trade.mapper.ItemMapper;
import com.campus.trade.mapper.TradeOrderMapper;
import com.campus.trade.security.LoginUser;
import com.campus.trade.security.UserContext;
import com.campus.trade.service.ItemService;
import com.campus.trade.vo.ItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemMapper itemMapper;
    private final CategoryMapper categoryMapper;
    private final TradeOrderMapper tradeOrderMapper;

    @Override
    public PageResult<ItemVO> page(ItemQueryDTO query) {
        Page<ItemVO> page = buildPage(query);
        IPage<ItemVO> result = itemMapper.selectItemPage(page, query);
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public ItemVO detail(Long id) {
        ItemVO vo = itemMapper.selectItemDetail(id);
        if (vo == null) {
            throw new BusinessException("商品不存在或已删除");
        }
        // 浏览量用 SQL 自增，避免"查出来 +1 再写回"在并发下丢失计数
        itemMapper.update(null, Wrappers.<Item>lambdaUpdate()
                .eq(Item::getId, id)
                .setSql("view_count = view_count + 1"));
        vo.setViewCount(vo.getViewCount() == null ? 1 : vo.getViewCount() + 1);

        LoginUser current = UserContext.get();
        vo.setMine(current != null && Objects.equals(current.getId(), vo.getSellerId()));
        vo.setHasPendingOrder(tradeOrderMapper.countPendingByItem(id) > 0);
        return vo;
    }

    @Override
    public Long create(ItemSaveDTO dto) {
        checkCategory(dto.getCategoryId());
        Item item = new Item();
        copy(dto, item);
        item.setSellerId(UserContext.userId());
        // BR-06：新发布的商品一律从"在售"开始
        item.setStatus("ON_SALE");
        item.setViewCount(0);
        itemMapper.insert(item);
        return item.getId();
    }

    @Override
    public void update(Long id, ItemSaveDTO dto) {
        Item item = requireOwnItem(id);
        // BR-08：已预订 / 已售出不允许改价改描述，否则影响进行中的订单
        if (!"ON_SALE".equals(item.getStatus()) && !"OFF_SHELF".equals(item.getStatus())) {
            throw new BusinessException("商品已预订或已售出，不能修改");
        }
        checkCategory(dto.getCategoryId());
        copy(dto, item);
        itemMapper.updateById(item);
    }

    @Override
    public void delete(Long id) {
        requireOwnItem(id);
        // BR-08：有进行中订单的商品不能删除
        if (tradeOrderMapper.countPendingByItem(id) > 0) {
            throw new BusinessException("该商品还有进行中的订单，不能删除");
        }
        itemMapper.deleteById(id);
    }

    @Override
    public void offShelf(Long id) {
        requireOwnItem(id);
        int rows = itemMapper.updateStatus(id, "ON_SALE", "OFF_SHELF");
        if (rows == 0) {
            throw new BusinessException("只有在售的商品才能下架");
        }
    }

    @Override
    public void onShelf(Long id) {
        Item item = requireOwnItem(id);
        if (!"OFF_SHELF".equals(item.getStatus())) {
            throw new BusinessException("只有已下架的商品才能重新上架");
        }
        if (tradeOrderMapper.countPendingByItem(id) > 0) {
            throw new BusinessException("该商品有进行中的订单，不能上架");
        }
        itemMapper.updateStatus(id, "OFF_SHELF", "ON_SALE");
    }

    @Override
    public PageResult<ItemVO> mine(ItemQueryDTO query) {
        // 卖家条件由后端强制赋值，前端传什么都不生效，防止越权查看他人"我的发布"
        query.setSellerId(UserContext.userId());
        return page(query);
    }

    @Override
    public void adminOffShelf(Long id) {
        Item item = itemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("商品不存在或已删除");
        }
        int rows = itemMapper.updateStatus(id, "ON_SALE", "OFF_SHELF");
        if (rows == 0) {
            throw new BusinessException("该商品当前不是在售状态，无需下架");
        }
    }

    /** 取商品并校验归属：只能操作自己发布的商品（BR-07） */
    private Item requireOwnItem(Long id) {
        Item item = itemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("商品不存在或已删除");
        }
        if (!Objects.equals(item.getSellerId(), UserContext.userId())) {
            throw new BusinessException("只能操作自己发布的商品");
        }
        return item;
    }

    private void checkCategory(Long categoryId) {
        if (categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException("分类不存在");
        }
    }

    private void copy(ItemSaveDTO dto, Item item) {
        item.setTitle(dto.getTitle().trim());
        item.setDescription(dto.getDescription());
        item.setPrice(scale(dto.getPrice()));
        item.setOriginalPrice(dto.getOriginalPrice() == null ? null : scale(dto.getOriginalPrice()));
        item.setCategoryId(dto.getCategoryId());
        item.setConditionLevel(dto.getConditionLevel());
        item.setCoverImage(dto.getCoverImage());
        item.setContact(dto.getContact());
        item.setCampus(dto.getCampus());
    }

    /** 金额统一保留两位小数 */
    private BigDecimal scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private Page<ItemVO> buildPage(ItemQueryDTO query) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1 ? 12 : Math.min(query.getPageSize(), 100);
        return new Page<>(pageNum, pageSize);
    }
}
