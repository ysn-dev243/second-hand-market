package com.campus.trade.service.impl;

import com.campus.trade.mapper.CategoryMapper;
import com.campus.trade.mapper.StatsMapper;
import com.campus.trade.security.UserContext;
import com.campus.trade.service.StatsService;
import com.campus.trade.vo.CategoryStatVO;
import com.campus.trade.vo.MyStatsVO;
import com.campus.trade.vo.StatsOverviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final StatsMapper statsMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public StatsOverviewVO overview() {
        return statsMapper.selectOverview();
    }

    @Override
    public List<CategoryStatVO> categoryStats() {
        return categoryMapper.selectCategoryStats();
    }

    @Override
    public MyStatsVO mine() {
        return statsMapper.selectMyStats(UserContext.userId());
    }
}
