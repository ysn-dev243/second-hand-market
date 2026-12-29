package com.campus.trade.controller;

import com.campus.trade.common.PageResult;
import com.campus.trade.common.Result;
import com.campus.trade.dto.ItemQueryDTO;
import com.campus.trade.dto.ItemSaveDTO;
import com.campus.trade.service.ItemService;
import com.campus.trade.vo.ItemVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/item")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    /** 商品分页浏览，匿名可访问 */
    @GetMapping("/page")
    public Result<PageResult<ItemVO>> page(ItemQueryDTO query) {
        return Result.ok(itemService.page(query));
    }

    /** 商品详情，匿名可访问 */
    @GetMapping("/{id}")
    public Result<ItemVO> detail(@PathVariable Long id) {
        return Result.ok(itemService.detail(id));
    }

    /** 我的发布（只查自己的，需要登录） */
    @GetMapping("/mine")
    public Result<PageResult<ItemVO>> mine(ItemQueryDTO query) {
        return Result.ok(itemService.mine(query));
    }

    /** 发布商品 */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ItemSaveDTO dto) {
        return Result.ok(itemService.create(dto));
    }

    /** 编辑商品 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ItemSaveDTO dto) {
        itemService.update(id, dto);
        return Result.ok();
    }

    /** 删除商品 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        itemService.delete(id);
        return Result.ok();
    }

    /** 下架 */
    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelf(@PathVariable Long id) {
        itemService.offShelf(id);
        return Result.ok();
    }

    /** 重新上架 */
    @PutMapping("/{id}/on-shelf")
    public Result<Void> onShelf(@PathVariable Long id) {
        itemService.onShelf(id);
        return Result.ok();
    }
}
