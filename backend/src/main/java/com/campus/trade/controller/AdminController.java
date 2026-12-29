package com.campus.trade.controller;

import com.campus.trade.common.PageResult;
import com.campus.trade.common.Result;
import com.campus.trade.dto.ItemQueryDTO;
import com.campus.trade.dto.OrderQueryDTO;
import com.campus.trade.dto.UserQueryDTO;
import com.campus.trade.entity.User;
import com.campus.trade.service.AdminService;
import com.campus.trade.service.ItemService;
import com.campus.trade.service.OrderService;
import com.campus.trade.vo.ItemVO;
import com.campus.trade.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端接口：/api/admin/** 由 AuthInterceptor 统一校验 ADMIN 角色
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ItemService itemService;
    private final OrderService orderService;

    /** 用户列表 */
    @GetMapping("/user/page")
    public Result<PageResult<User>> userPage(UserQueryDTO query) {
        return Result.ok(adminService.userPage(query));
    }

    /** 启用 / 禁用用户 */
    @PutMapping("/user/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminService.updateUserStatus(id, status);
        return Result.ok();
    }

    /** 商品列表（管理端不过滤卖家） */
    @GetMapping("/item/page")
    public Result<PageResult<ItemVO>> itemPage(ItemQueryDTO query) {
        return Result.ok(itemService.page(query));
    }

    /** 强制下架违规商品 */
    @PutMapping("/item/{id}/off-shelf")
    public Result<Void> offShelf(@PathVariable Long id) {
        itemService.adminOffShelf(id);
        return Result.ok();
    }

    /** 全部订单 */
    @GetMapping("/order/page")
    public Result<PageResult<OrderVO>> orderPage(OrderQueryDTO query) {
        return Result.ok(orderService.all(query));
    }
}
