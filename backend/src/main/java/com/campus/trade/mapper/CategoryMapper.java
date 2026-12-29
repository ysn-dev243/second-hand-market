package com.campus.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.trade.entity.Category;
import com.campus.trade.vo.CategoryStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 按分类统计在售与已售数量（SUM(CASE WHEN ...) 分组统计）
     */
    @Select("""
            SELECT c.id AS categoryId,
                   c.name AS categoryName,
                   SUM(CASE WHEN i.status = 'ON_SALE' THEN 1 ELSE 0 END) AS onSaleCount,
                   SUM(CASE WHEN i.status = 'SOLD' THEN 1 ELSE 0 END)    AS soldCount
            FROM category c
            LEFT JOIN item i ON i.category_id = c.id AND i.deleted = 0
            WHERE c.deleted = 0
            GROUP BY c.id, c.name, c.sort
            ORDER BY c.sort ASC
            """)
    List<CategoryStatVO> selectCategoryStats();
}
