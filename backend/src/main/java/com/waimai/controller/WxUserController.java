package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.BalanceRecord;
import com.waimai.entity.OrderInfo;
import com.waimai.entity.WxUser;
import com.waimai.service.OrderService;
import com.waimai.service.WxUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 微信用户管理控制器
 * 后台管理端 + 小程序端余额/支付密码相关接口
 */
@RestController
@RequestMapping("/api/wx-user")
public class WxUserController {

    @Autowired
    private WxUserService wxUserService;

    @Autowired
    private OrderService orderService;

    // ========== 后台管理端接口 ==========

    @GetMapping("/list")
    public Result<PageResult<WxUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String phone) {
        PageResult<WxUser> page = wxUserService.listPage(pageNum, pageSize, nickname, phone);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<WxUser> detail(@PathVariable Long id) {
        WxUser wxUser = wxUserService.getById(id);
        return Result.success(wxUser);
    }

    @PutMapping("/status")
    public Result<String> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        wxUserService.updateStatus(id, status);
        return Result.success();
    }

    @GetMapping("/{userId}/orders")
    public Result<PageResult<OrderInfo>> userOrders(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<OrderInfo> page = orderService.list(pageNum, pageSize, userId, null, null, null, null, null);
        return Result.success(page);
    }

    // ========== 小程序端接口 ==========

    /** 获取当前用户信息（含余额） */
    @GetMapping("/wx/info")
    public Result<WxUser> wxInfo(HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) return Result.error("请先登录");
        WxUser user = wxUserService.getById(wxUserId);
        return Result.success(user);
    }

    /** 设置/修改支付密码 */
    @PostMapping("/wx/pay-password")
    public Result<String> setPayPassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) return Result.error("请先登录");
        String payPassword = params.get("payPassword");
        if (payPassword == null || payPassword.length() != 6) {
            return Result.error("支付密码必须为6位数字");
        }
        wxUserService.setPayPassword(wxUserId, payPassword);
        return Result.success();
    }

    /** 验证支付密码 */
    @PostMapping("/wx/verify-pay-password")
    public Result<String> verifyPayPassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) return Result.error("请先登录");
        String payPassword = params.get("payPassword");
        boolean ok = wxUserService.verifyPayPassword(wxUserId, payPassword);
        if (!ok) return Result.error("支付密码错误");
        return Result.success();
    }

    /** 充值余额 */
    @PostMapping("/wx/recharge")
    public Result<String> recharge(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) return Result.error("请先登录");
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        String payPassword = params.get("payPassword").toString();
        if (!wxUserService.verifyPayPassword(wxUserId, payPassword)) {
            return Result.error("支付密码错误");
        }
        wxUserService.recharge(wxUserId, amount, payPassword);
        WxUser user = wxUserService.getById(wxUserId);
        return Result.success("充值成功，当前余额 ¥" + user.getBalance());
    }

    /** 查询余额变动记录 */
    @GetMapping("/wx/balance-records")
    public Result<List<BalanceRecord>> balanceRecords(HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) return Result.error("请先登录");
        List<BalanceRecord> records = wxUserService.getBalanceRecords(wxUserId);
        return Result.success(records);
    }
}
