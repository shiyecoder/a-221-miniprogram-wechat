package com.waimai.mapper;

import com.waimai.entity.Food;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 菜品 Mapper 接口
 */
@Mapper
public interface FoodMapper {

    /** 分页查询菜品列表（支持名称、分类、商家筛选） */
    List<Food> selectList(@Param("merchantId") Long merchantId,
                          @Param("categoryId") Long categoryId,
                          @Param("name") String name,
                          @Param("status") Integer status);

    /** 根据ID查询菜品 */
    Food selectById(@Param("id") Long id);

    /** 新增菜品 */
    int insert(Food food);

    /** 更新菜品 */
    int update(Food food);

    /** 更新菜品状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 删除菜品 */
    int deleteById(@Param("id") Long id);

    /** 微信端：按商家和分类查询上架菜品 */
    List<Food> selectWxList(@Param("merchantId") Long merchantId, @Param("categoryId") Long categoryId);

    /** 微信端：查询热门菜品（按销量排序） */
    List<Food> selectHotFoods(@Param("limit") Integer limit);

    /** 微信端：按关键字搜索上架菜品（跨商家） */
    List<Food> selectWxSearch(@Param("keyword") String keyword);

    /** 更新菜品销量 */
    int updateSales(@Param("id") Long id, @Param("increment") Integer increment);

    /** 减少菜品库存 */
    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /** 查询各分类销售额 */
    List<Map<String, Object>> selectCategorySales();

    /** 查询热销菜品排行 */
    List<Map<String, Object>> selectHotFoodRank(@Param("limit") Integer limit);

    /** 商家端：查询各分类销售额 */
    List<Map<String, Object>> selectCategorySalesByMerchant(@Param("merchantId") Long merchantId);

    /** 商家端：查询热销菜品排行 */
    List<Map<String, Object>> selectHotFoodRankByMerchant(@Param("merchantId") Long merchantId, @Param("limit") Integer limit);

    /** 商家端：统计菜品总数 */
    int countByMerchant(@Param("merchantId") Long merchantId);
}
