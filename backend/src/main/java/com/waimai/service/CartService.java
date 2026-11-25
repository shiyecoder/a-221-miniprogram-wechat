package com.waimai.service;

import com.waimai.entity.Cart;
import java.util.List;

/**
 * 购物车 Service 接口
 */
public interface CartService {

    /** 查询用户购物车 */
    List<Cart> listByUserId(Long userId);

    /** 添加到购物车 */
    void add(Cart cart);

    /** 更新购物车数量 */
    void updateQuantity(Long id, Integer quantity);

    /** 删除购物车项 */
    void deleteById(Long id);

    /** 清空用户某商家的购物车 */
    void clear(Long userId, Long merchantId);
}
