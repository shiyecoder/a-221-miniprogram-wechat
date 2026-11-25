package com.waimai.service;

import com.waimai.common.PageResult;
import com.waimai.entity.Food;

import java.util.List;

/**
 * 菜品 Service 接口
 */
public interface FoodService {

    /** 分页查询菜品列表 */
    PageResult<Food> list(Integer pageNum, Integer pageSize, Long merchantId, Long categoryId, String name, Integer status);

    /** 根据ID获取菜品详情 */
    Food getById(Long id);

    /** 新增菜品 */
    void save(Food food);

    /** 更新菜品 */
    void update(Food food);

    /** 更新菜品状态 */
    void updateStatus(Long id, Integer status);

    /** 删除菜品 */
    void deleteById(Long id);

    /** 微信端：按商家和分类查询菜品 */
    List<Food> wxList(Long merchantId, Long categoryId);

    /** 微信端：按关键字搜索菜品 */
    List<Food> wxSearch(String keyword);

    /** 微信端：查询热门菜品 */
    List<Food> hotFoods(Integer limit);
}
