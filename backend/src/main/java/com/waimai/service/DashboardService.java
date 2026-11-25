package com.waimai.service;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘统计 Service 接口
 */
public interface DashboardService {

    /** 获取概览统计数据 */
    Map<String, Object> getOverview();

    /** 获取今日订单趋势（按小时） */
    List<Map<String, Object>> getOrderTrend();

    /** 获取本周营业额 */
    List<Map<String, Object>> getWeeklyRevenue();

    /** 获取各分类销售额 */
    List<Map<String, Object>> getCategorySales();

    /** 获取各状态订单分布 */
    List<Map<String, Object>> getOrderStatusCount();

    /** 获取热销菜品排行 */
    List<Map<String, Object>> getHotFoods();

    /** 获取近30天用户增长趋势 */
    List<Map<String, Object>> getUserGrowth();

    /** 商家端：获取概览统计 */
    Map<String, Object> getMerchantOverview(Long merchantId);

    /** 商家端：今日订单趋势 */
    List<Map<String, Object>> getMerchantOrderTrend(Long merchantId);

    /** 商家端：本周营收 */
    List<Map<String, Object>> getMerchantWeeklyRevenue(Long merchantId);

    /** 商家端：分类销量 */
    List<Map<String, Object>> getMerchantCategorySales(Long merchantId);

    /** 商家端：订单状态分布 */
    List<Map<String, Object>> getMerchantOrderStatus(Long merchantId);

    /** 商家端：热销菜品排行 */
    List<Map<String, Object>> getMerchantHotFoods(Long merchantId);

    /** 商家端：最新评价 */
    List<Map<String, Object>> getMerchantRecentReviews(Long merchantId);
}
