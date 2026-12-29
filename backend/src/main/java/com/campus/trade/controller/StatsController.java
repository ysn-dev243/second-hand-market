package com.campus.trade.controller;

import com.campus.trade.common.Result;
import com.campus.trade.service.StatsService;
import com.campus.trade.vo.CategoryStatVO;
import com.campus.trade.vo.MyStatsVO;
import com.campus.trade.vo.StatsOverviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    /** 平台概览（首页顶部数字，匿名可访问） */
    @GetMapping("/overview")
    public Result<StatsOverviewVO> overview() {
        return Result.ok(statsService.overview());
    }

    /** 分类统计（柱状图） */
    @GetMapping("/category")
    public Result<List<CategoryStatVO>> categoryStats() {
        return Result.ok(statsService.categoryStats());
    }

    /** 我的统计 */
    @GetMapping("/mine")
    public Result<MyStatsVO> mine() {
        return Result.ok(statsService.mine());
    }
}
