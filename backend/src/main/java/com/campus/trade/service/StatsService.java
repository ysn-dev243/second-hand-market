package com.campus.trade.service;

import com.campus.trade.vo.CategoryStatVO;
import com.campus.trade.vo.MyStatsVO;
import com.campus.trade.vo.StatsOverviewVO;

import java.util.List;

public interface StatsService {

    /** 平台概览统计 */
    StatsOverviewVO overview();

    /** 分类维度统计（在售 / 已售） */
    List<CategoryStatVO> categoryStats();

    /** 我的统计 */
    MyStatsVO mine();
}
