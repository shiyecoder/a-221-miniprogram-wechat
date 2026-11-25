package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.Coupon;
import com.waimai.entity.UserCoupon;
import com.waimai.service.CouponService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 优惠券控制器
 * 管理优惠券的增删改查，以及微信小程序端的优惠券领取和查看
 */
@RestController
@RequestMapping("/api/coupon")
public class CouponController {

    @Autowired
    private CouponService couponService;

    /**
     * 分页查询优惠券列表（后台管理，支持商家、名称、类型、状态筛选）
     */
    @GetMapping("/list")
    public Result<PageResult<Coupon>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        PageResult<Coupon> page = couponService.list(pageNum, pageSize, merchantId, name, type, status);
        return Result.success(page);
    }

    /**
     * 新增优惠券
     */
    @PostMapping("/save")
    public Result<String> save(@RequestBody Coupon coupon) {
        couponService.save(coupon);
        return Result.success();
    }

    /**
     * 更新优惠券
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Coupon coupon) {
        couponService.update(coupon);
        return Result.success();
    }

    /**
     * 切换优惠券状态（启用/禁用）
     */
    @PutMapping("/status")
    public Result<String> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        couponService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 删除优惠券
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        couponService.deleteById(id);
        return Result.success();
    }

    /**
     * 微信小程序：获取可领取的优惠券列表
     */
    @GetMapping("/wx/list")
    public Result<List<Coupon>> wxList(@RequestParam(required = false) Long merchantId) {
        List<Coupon> list = couponService.wxList(merchantId);
        return Result.success(list);
    }

    /**
     * 微信小程序：领取优惠券
     */
    @PostMapping("/wx/receive")
    public Result<String> wxReceive(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        Long couponId = Long.valueOf(params.get("couponId").toString());
        couponService.receive(wxUserId, couponId);
        return Result.success();
    }

    /**
     * 微信小程序：获取用户的优惠券列表
     */
    @GetMapping("/wx/my")
    public Result<List<UserCoupon>> wxMyCoupons(
            HttpServletRequest request,
            @RequestParam(required = false) Integer status) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        List<UserCoupon> list = couponService.myCoupons(wxUserId, status);
        return Result.success(list);
    }
}
