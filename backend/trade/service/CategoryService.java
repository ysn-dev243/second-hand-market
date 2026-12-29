package com.campus.trade.service;

import com.campus.trade.entity.Category;

import java.util.List;

public interface CategoryService {

    /** 分类列表（按 sort 升序） */
    List<Category> list();
}
