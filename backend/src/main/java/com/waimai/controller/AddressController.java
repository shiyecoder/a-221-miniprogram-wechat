package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.UserAddress;
import com.waimai.service.UserAddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收货地址控制器
 * 微信小程序端的收货地址管理（增删改查、设置默认地址）
 */
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private UserAddressService userAddressService;

    /**
     * 获取用户收货地址列表
     */
    @GetMapping("/wx/list")
    public Result<List<UserAddress>> wxList(HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        List<UserAddress> list = userAddressService.listByUserId(wxUserId);
        return Result.success(list);
    }

    /**
     * 新增收货地址
     */
    @PostMapping("/wx/save")
    public Result<String> wxSave(@RequestBody UserAddress address, HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        address.setUserId(wxUserId);
        userAddressService.save(address);
        return Result.success();
    }

    /**
     * 更新收货地址
     */
    @PutMapping("/wx/update")
    public Result<String> wxUpdate(@RequestBody UserAddress address, HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        address.setUserId(wxUserId);
        userAddressService.update(address);
        return Result.success();
    }

    /**
     * 删除收货地址
     */
    @DeleteMapping("/wx/{id}")
    public Result<String> wxDelete(@PathVariable Long id) {
        userAddressService.deleteById(id);
        return Result.success();
    }

    /**
     * 设置默认地址
     */
    @PutMapping("/wx/default/{id}")
    public Result<String> wxSetDefault(@PathVariable Long id, HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        userAddressService.setDefault(wxUserId, id);
        return Result.success();
    }
}
