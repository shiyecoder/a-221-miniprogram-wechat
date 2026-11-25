package com.waimai.service;

import com.waimai.common.PageResult;
import com.waimai.entity.FoodCategory;

import java.util.List;

/**
 * 菜品分类 Service 接口
 */
public interface FoodCategoryService {

    /** 分页查询分类列表 */
    PageResult<FoodCategory> list(Integer pageNum, Integer pageSize, Long merchantId, String name);

    /** 查询所有分类（下拉选择用） */
    List<FoodCategory> listAll(Long merchantId);

    /** 新增分类 */
    void save(FoodCategory category);

    /** 更新分类 */
    void update(FoodCategory category);

    /** 删除分类 */
    void deleteById(Long id);

    /** 微信端：根据商家ID查询分类 */
    List<FoodCategory> listByMerchantId(Long merchantId);

    /** 微信端：获取所有去重分类名 */
    List<String> getDistinctNames();
}
