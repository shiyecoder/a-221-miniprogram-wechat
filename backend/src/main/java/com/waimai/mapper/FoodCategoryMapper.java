package com.waimai.mapper;

import com.waimai.entity.FoodCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 菜品分类 Mapper 接口
 */
@Mapper
public interface FoodCategoryMapper {

    /** 分页查询分类列表 */
    List<FoodCategory> selectList(@Param("merchantId") Long merchantId, @Param("name") String name);

    /** 查询所有分类（下拉选择用） */
    List<FoodCategory> selectAll(@Param("merchantId") Long merchantId);

    /** 根据ID查询分类 */
    FoodCategory selectById(@Param("id") Long id);

    /** 新增分类 */
    int insert(FoodCategory category);

    /** 更新分类 */
    int update(FoodCategory category);

    /** 删除分类 */
    int deleteById(@Param("id") Long id);

    /** 根据商家ID查询分类列表（微信端） */
    List<FoodCategory> selectByMerchantId(@Param("merchantId") Long merchantId);

    /** 微信端：查询所有去重分类名 */
    List<String> selectDistinctNames();
}
