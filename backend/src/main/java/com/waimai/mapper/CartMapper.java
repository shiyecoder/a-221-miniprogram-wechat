package com.waimai.mapper;

import com.waimai.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 购物车 Mapper 接口
 */
@Mapper
public interface CartMapper {

    /** 查询用户购物车列表（含菜品信息） */
    List<Cart> selectByUserId(@Param("userId") Long userId);

    /** 查询用户某商家的购物车列表 */
    List<Cart> selectByUserIdAndMerchantId(@Param("userId") Long userId, @Param("merchantId") Long merchantId);

    /** 查询购物车中是否已有该菜品 */
    Cart selectByUserIdAndFoodId(@Param("userId") Long userId, @Param("foodId") Long foodId);

    /** 新增购物车记录 */
    int insert(Cart cart);

    /** 更新购物车数量 */
    int updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);

    /** 删除购物车记录 */
    int deleteById(@Param("id") Long id);

    /** 清空用户某商家的购物车 */
    int clearByUserIdAndMerchantId(@Param("userId") Long userId, @Param("merchantId") Long merchantId);

    /** 根据ID查询购物车 */
    Cart selectById(@Param("id") Long id);
}
