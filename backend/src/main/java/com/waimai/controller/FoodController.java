package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.Food;
import com.waimai.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 菜品控制器
 * 管理菜品的增删改查、上下架，以及微信小程序端的菜品查询
 */
@RestController
@RequestMapping("/api/food")
public class FoodController {

    @Autowired
    private FoodService foodService;

    /**
     * 分页查询菜品列表（后台管理，支持多条件筛选）
     */
    @GetMapping("/list")
    public Result<PageResult<Food>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        PageResult<Food> page = foodService.list(pageNum, pageSize, merchantId, categoryId, name, status);
        return Result.success(page);
    }

    /**
     * 获取菜品详情
     */
    @GetMapping("/{id}")
    public Result<Food> detail(@PathVariable Long id) {
        Food food = foodService.getById(id);
        return Result.success(food);
    }

    /**
     * 新增菜品
     */
    @PostMapping("/save")
    public Result<String> save(@RequestBody Food food) {
        foodService.save(food);
        return Result.success();
    }

    /**
     * 更新菜品
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Food food) {
        foodService.update(food);
        return Result.success();
    }

    /**
     * 切换菜品状态（上架/下架）
     */
    @PutMapping("/status")
    public Result<String> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        foodService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 删除菜品
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        foodService.deleteById(id);
        return Result.success();
    }

    /**
     * 微信小程序：按商家和分类查询菜品列表
     */
    @GetMapping("/wx/list")
    public Result<List<Food>> wxList(
            @RequestParam Long merchantId,
            @RequestParam(required = false) Long categoryId) {
        List<Food> list = foodService.wxList(merchantId, categoryId);
        return Result.success(list);
    }

    /**
     * 微信小程序：搜索菜品（跨商家，按关键字匹配名称和描述）
     */
    @GetMapping("/wx/search")
    public Result<List<Food>> wxSearch(@RequestParam(required = false) String keyword) {
        List<Food> list = foodService.wxSearch(keyword);
        return Result.success(list);
    }

    /**
     * 微信小程序：获取菜品详情
     */
    @GetMapping("/wx/{id}")
    public Result<Food> wxDetail(@PathVariable Long id) {
        Food food = foodService.getById(id);
        return Result.success(food);
    }

    /**
     * 微信小程序：获取热门菜品
     */
    @GetMapping("/wx/hot")
    public Result<List<Food>> hotFoods(@RequestParam(defaultValue = "10") Integer limit) {
        List<Food> list = foodService.hotFoods(limit);
        return Result.success(list);
    }
}
