package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.Cart;
import com.waimai.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 购物车控制器
 * 微信小程序端的购物车管理（添加、修改数量、删除、清空）
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 获取用户购物车列表
     */
    @GetMapping("/wx/list")
    public Result<List<Cart>> wxList(HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        List<Cart> list = cartService.listByUserId(wxUserId);
        return Result.success(list);
    }

    /**
     * 添加菜品到购物车
     * 若已存在则增加数量
     */
    @PostMapping("/wx/add")
    public Result<String> wxAdd(@RequestBody Cart cart, HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        cart.setUserId(wxUserId);
        cartService.add(cart);
        return Result.success();
    }

    /**
     * 更新购物车中菜品数量
     * 数量为0时自动删除该项
     */
    @PutMapping("/wx/update")
    public Result<String> wxUpdate(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        cartService.updateQuantity(id, quantity);
        return Result.success();
    }

    /**
     * 从购物车中移除某项
     */
    @DeleteMapping("/wx/{id}")
    public Result<String> wxDelete(@PathVariable Long id) {
        cartService.deleteById(id);
        return Result.success();
    }

    /**
     * 清空用户购物车（按商家清空）
     */
    @DeleteMapping("/wx/clear")
    public Result<String> wxClear(
            HttpServletRequest request,
            @RequestParam Long merchantId) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        cartService.clear(wxUserId, merchantId);
        return Result.success();
    }
}
