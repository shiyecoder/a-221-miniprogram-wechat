package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.Merchant;
import com.waimai.service.MerchantService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 商家控制器
 * 管理商家的增删改查、审核、以及微信小程序端的商家查询
 */
@RestController
@RequestMapping("/api/merchant")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    /**
     * 分页查询商家列表（后台管理）
     */
    @GetMapping("/list")
    public Result<PageResult<Merchant>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        PageResult<Merchant> page = merchantService.list(pageNum, pageSize, name, status);
        return Result.success(page);
    }

    /**
     * 获取商家详情
     */
    @GetMapping("/{id}")
    public Result<Merchant> detail(@PathVariable Long id) {
        Merchant merchant = merchantService.getById(id);
        return Result.success(merchant);
    }

    /**
     * 新增商家
     */
    @PostMapping("/save")
    public Result<String> save(@RequestBody Merchant merchant) {
        merchantService.save(merchant);
        return Result.success();
    }

    /**
     * 更新商家信息
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Merchant merchant) {
        merchantService.update(merchant);
        return Result.success();
    }

    /**
     * 更新商家状态（审核通过/拒绝/禁用）
     */
    @PutMapping("/status")
    public Result<String> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        merchantService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 获取当前商家的店铺信息（商家端）
     * 通过登录用户的userId查找关联的商家
     */
    @GetMapping("/shop")
    public Result<Merchant> getShop(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        Merchant merchant = merchantService.getByUserId(userId);
        return Result.success(merchant);
    }

    /**
     * 更新当前商家的店铺信息（商家端）
     */
    @PutMapping("/shop")
    public Result<String> updateShop(@RequestBody Merchant merchant, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        Merchant existing = merchantService.getByUserId(userId);
        if (existing == null) {
            return Result.error("商家信息不存在");
        }
        merchant.setId(existing.getId());
        merchantService.update(merchant);
        return Result.success();
    }

    /**
     * 微信小程序：获取商家列表（仅显示正常营业的商家）
     */
    @GetMapping("/wx/list")
    public Result<List<Merchant>> wxList(@RequestParam(required = false) String name) {
        List<Merchant> list = merchantService.wxList(name);
        return Result.success(list);
    }

    /**
     * 微信小程序：获取商家详情
     */
    @GetMapping("/wx/{id}")
    public Result<Merchant> wxDetail(@PathVariable Long id) {
        Merchant merchant = merchantService.getById(id);
        return Result.success(merchant);
    }
}
