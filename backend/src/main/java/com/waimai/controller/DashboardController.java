package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.Merchant;
import com.waimai.mapper.MerchantMapper;
import com.waimai.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘控制器
 * 提供后台管理系统首页的各类统计数据
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private MerchantMapper merchantMapper;

    /**
     * 概览统计数据
     * 包含：今日订单数、今日营业额、用户总数、商家总数
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = dashboardService.getOverview();
        return Result.success(data);
    }

    /**
     * 今日订单趋势（按小时统计）
     */
    @GetMapping("/order-trend")
    public Result<List<Map<String, Object>>> orderTrend() {
        List<Map<String, Object>> data = dashboardService.getOrderTrend();
        return Result.success(data);
    }

    /**
     * 本周营业额数据（按天统计）
     */
    @GetMapping("/weekly-revenue")
    public Result<List<Map<String, Object>>> weeklyRevenue() {
        List<Map<String, Object>> data = dashboardService.getWeeklyRevenue();
        return Result.success(data);
    }

    /**
     * 各分类销售额分布
     */
    @GetMapping("/category-sales")
    public Result<List<Map<String, Object>>> categorySales() {
        List<Map<String, Object>> data = dashboardService.getCategorySales();
        return Result.success(data);
    }

    /**
     * 各状态订单分布
     */
    @GetMapping("/order-status")
    public Result<List<Map<String, Object>>> orderStatus() {
        List<Map<String, Object>> data = dashboardService.getOrderStatusCount();
        return Result.success(data);
    }

    /**
     * 热销菜品排行（Top 10）
     */
    @GetMapping("/hot-foods")
    public Result<List<Map<String, Object>>> hotFoods() {
        List<Map<String, Object>> data = dashboardService.getHotFoods();
        return Result.success(data);
    }

    /**
     * 近30天用户增长趋势
     */
    @GetMapping("/user-growth")
    public Result<List<Map<String, Object>>> userGrowth() {
        List<Map<String, Object>> data = dashboardService.getUserGrowth();
        return Result.success(data);
    }

    private Long getMerchantId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return null;
        Merchant merchant = merchantMapper.selectByUserId(userId);
        return merchant != null ? merchant.getId() : null;
    }

    @GetMapping("/merchant/overview")
    public Result<Map<String, Object>> merchantOverview(HttpServletRequest request) {
        Long merchantId = getMerchantId(request);
        if (merchantId == null) return Result.error("未找到关联商家");
        return Result.success(dashboardService.getMerchantOverview(merchantId));
    }

    @GetMapping("/merchant/order-trend")
    public Result<List<Map<String, Object>>> merchantOrderTrend(HttpServletRequest request) {
        Long merchantId = getMerchantId(request);
        if (merchantId == null) return Result.error("未找到关联商家");
        return Result.success(dashboardService.getMerchantOrderTrend(merchantId));
    }

    @GetMapping("/merchant/weekly-revenue")
    public Result<List<Map<String, Object>>> merchantWeeklyRevenue(HttpServletRequest request) {
        Long merchantId = getMerchantId(request);
        if (merchantId == null) return Result.error("未找到关联商家");
        return Result.success(dashboardService.getMerchantWeeklyRevenue(merchantId));
    }

    @GetMapping("/merchant/category-sales")
    public Result<List<Map<String, Object>>> merchantCategorySales(HttpServletRequest request) {
        Long merchantId = getMerchantId(request);
        if (merchantId == null) return Result.error("未找到关联商家");
        return Result.success(dashboardService.getMerchantCategorySales(merchantId));
    }

    @GetMapping("/merchant/order-status")
    public Result<List<Map<String, Object>>> merchantOrderStatus(HttpServletRequest request) {
        Long merchantId = getMerchantId(request);
        if (merchantId == null) return Result.error("未找到关联商家");
        return Result.success(dashboardService.getMerchantOrderStatus(merchantId));
    }

    @GetMapping("/merchant/hot-foods")
    public Result<List<Map<String, Object>>> merchantHotFoods(HttpServletRequest request) {
        Long merchantId = getMerchantId(request);
        if (merchantId == null) return Result.error("未找到关联商家");
        return Result.success(dashboardService.getMerchantHotFoods(merchantId));
    }

    @GetMapping("/merchant/recent-reviews")
    public Result<List<Map<String, Object>>> merchantRecentReviews(HttpServletRequest request) {
        Long merchantId = getMerchantId(request);
        if (merchantId == null) return Result.error("未找到关联商家");
        return Result.success(dashboardService.getMerchantRecentReviews(merchantId));
    }
}
