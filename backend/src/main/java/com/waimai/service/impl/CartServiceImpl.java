package com.waimai.service.impl;

import com.waimai.entity.Cart;
import com.waimai.mapper.CartMapper;
import com.waimai.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 购物车 Service 实现类
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Override
    public List<Cart> listByUserId(Long userId) {
        return cartMapper.selectByUserId(userId);
    }

    @Override
    public void add(Cart cart) {
        // 检查购物车中是否已有该菜品
        Cart existing = cartMapper.selectByUserIdAndFoodId(cart.getUserId(), cart.getFoodId());
        if (existing != null) {
            // 已存在则增加数量
            cartMapper.updateQuantity(existing.getId(), existing.getQuantity() + cart.getQuantity());
        } else {
            // 不存在则新增记录
            if (cart.getQuantity() == null) {
                cart.setQuantity(1);
            }
            cartMapper.insert(cart);
        }
    }

    @Override
    public void updateQuantity(Long id, Integer quantity) {
        if (quantity <= 0) {
            // 数量为0或负数时删除该项
            cartMapper.deleteById(id);
        } else {
            cartMapper.updateQuantity(id, quantity);
        }
    }

    @Override
    public void deleteById(Long id) {
        cartMapper.deleteById(id);
    }

    @Override
    public void clear(Long userId, Long merchantId) {
        cartMapper.clearByUserIdAndMerchantId(userId, merchantId);
    }
}
