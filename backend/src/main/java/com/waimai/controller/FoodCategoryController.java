package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.FoodCategory;
import com.waimai.service.FoodCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品分类控制器
 * 管理菜品分类的增删改查，以及微信小程序端的分类查询
 */
@RestController
@RequestMapping("/api/food-category")
public class FoodCategoryController {

    @Autowired
    private FoodCategoryService foodCategoryService;

    /**
     * 分页查询分类列表（后台管理）
     */
    @GetMapping("/list")
    public Result<PageResult<FoodCategory>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) String name) {
        PageResult<FoodCategory> page = foodCategoryService.list(pageNum, pageSize, merchantId, name);
        return Result.success(page);
    }

    /**
     * 获取所有分类（下拉选择用）
     */
    @GetMapping("/all")
    public Result<List<FoodCategory>> all(@RequestParam(required = false) Long merchantId) {
        List<FoodCategory> list = foodCategoryService.listAll(merchantId);
        return Result.success(list);
    }

    /**
     * 新增分类
     */
    @PostMapping("/save")
    public Result<String> save(@RequestBody FoodCategory category) {
        foodCategoryService.save(category);
        return Result.success();
    }

    /**
     * 更新分类
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody FoodCategory category) {
        foodCategoryService.update(category);
        return Result.success();
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        foodCategoryService.deleteById(id);
        return Result.success();
    }

    /**
     * 微信小程序：获取所有去重分类名（首页分类导航用）
     */
    @GetMapping("/wx/names")
    public Result<List<String>> wxCategoryNames() {
        List<String> names = foodCategoryService.getDistinctNames();
        return Result.success(names);
    }

    /**
     * 微信小程序：根据商家ID获取分类列表
     */
    @GetMapping("/wx/merchant/{merchantId}")
    public Result<List<FoodCategory>> wxListByMerchant(@PathVariable Long merchantId) {
        List<FoodCategory> list = foodCategoryService.listByMerchantId(merchantId);
        return Result.success(list);
    }
}
