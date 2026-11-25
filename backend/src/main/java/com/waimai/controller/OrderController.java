package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.OrderInfo;
import com.waimai.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 订单控制器
 * 管理订单的查询、状态更新，以及微信小程序端的下单、支付、取消操作
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 分页查询订单列表（后台管理，支持多条件筛选）
     */
    @GetMapping("/list")
    public Result<PageResult<OrderInfo>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        PageResult<OrderInfo> page = orderService.list(pageNum, pageSize, null, merchantId, status, orderNo, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 获取订单详情（含订单明细）
     */
    @GetMapping("/{id}")
    public Result<OrderInfo> detail(@PathVariable Long id) {
        OrderInfo order = orderService.getById(id);
        return Result.success(order);
    }

    /**
     * 更新订单状态（接单、配送、完成等）
     */
    @PutMapping("/status")
    public Result<String> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        orderService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 微信小程序：获取订单详情（含订单明细）
     */
    @GetMapping("/wx/{id}")
    public Result<OrderInfo> wxDetail(@PathVariable Long id) {
        OrderInfo order = orderService.getWxOrderDetail(id);
        return Result.success(order);
    }

    /**
     * 微信小程序：获取用户订单列表
     */
    @GetMapping("/wx/list")
    public Result<List<OrderInfo>> wxList(
            HttpServletRequest request,
            @RequestParam(required = false) Integer status) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        List<OrderInfo> list = orderService.wxList(wxUserId, status);
        return Result.success(list);
    }

    /**
     * 微信小程序：创建订单
     * 从购物车生成订单，自动计算金额、扣减库存、清空购物车
     */
    @PostMapping("/wx/create")
    public Result<OrderInfo> wxCreate(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        Long merchantId = Long.valueOf(params.get("merchantId").toString());
        Long addressId = Long.valueOf(params.get("addressId").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";
        Long userCouponId = params.get("userCouponId") != null ? Long.valueOf(params.get("userCouponId").toString()) : null;
        String payPassword = params.get("payPassword") != null ? params.get("payPassword").toString() : null;
        OrderInfo order = orderService.createOrder(wxUserId, merchantId, addressId, remark, userCouponId, payPassword);
        return Result.success(order);
    }

    /**
     * 微信小程序：取消订单
     */
    @PutMapping("/wx/cancel")
    public Result<String> wxCancel(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String cancelReason = params.get("cancelReason") != null ? params.get("cancelReason").toString() : "用户取消";
        orderService.cancelOrder(id, cancelReason);
        return Result.success();
    }

    /**
     * 微信小程序：支付订单（验证支付密码 + 扣余额）
     */
    @PutMapping("/wx/pay")
    public Result<String> wxPay(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String payPassword = params.get("payPassword") != null ? params.get("payPassword").toString() : null;
        orderService.payOrder(id, payPassword);
        return Result.success();
    }
}
