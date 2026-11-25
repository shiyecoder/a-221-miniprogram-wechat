package com.waimai.service.impl;

import com.waimai.entity.Review;
import com.waimai.mapper.*;
import com.waimai.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 仪表盘统计 Service 实现类
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private WxUserMapper wxUserMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private FoodMapper foodMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        // 今日订单数
        overview.put("todayOrders", orderInfoMapper.countTodayOrders());
        // 今日营业额
        BigDecimal revenue = orderInfoMapper.sumTodayRevenue();
        overview.put("todayRevenue", revenue != null ? revenue : BigDecimal.ZERO);
        // 用户总数（微信用户）
        overview.put("totalUsers", wxUserMapper.countTotal());
        // 商家总数
        overview.put("totalMerchants", merchantMapper.countTotal());
        return overview;
    }

    @Override
    public List<Map<String, Object>> getOrderTrend() {
        return orderInfoMapper.selectTodayOrderTrend();
    }

    @Override
    public List<Map<String, Object>> getWeeklyRevenue() {
        return orderInfoMapper.selectWeeklyRevenue();
    }

    @Override
    public List<Map<String, Object>> getCategorySales() {
        return foodMapper.selectCategorySales();
    }

    @Override
    public List<Map<String, Object>> getOrderStatusCount() {
        return orderInfoMapper.selectOrderStatusCount();
    }

    @Override
    public List<Map<String, Object>> getHotFoods() {
        return foodMapper.selectHotFoodRank(10);
    }

    @Override
    public List<Map<String, Object>> getUserGrowth() {
        return wxUserMapper.selectUserGrowth();
    }

    @Override
    public Map<String, Object> getMerchantOverview(Long merchantId) {
        Map<String, Object> overview = new HashMap<>();
        overview.put("todayOrders", orderInfoMapper.countTodayOrdersByMerchant(merchantId));
        BigDecimal revenue = orderInfoMapper.sumTodayRevenueByMerchant(merchantId);
        overview.put("todayRevenue", revenue != null ? revenue : BigDecimal.ZERO);
        overview.put("totalFoods", foodMapper.countByMerchant(merchantId));
        overview.put("pendingOrders", orderInfoMapper.countPendingOrdersByMerchant(merchantId));
        overview.put("totalReviews", reviewMapper.countByMerchant(merchantId));
        Double avgRating = reviewMapper.avgRatingByMerchant(merchantId);
        overview.put("avgRating", avgRating != null
                ? BigDecimal.valueOf(avgRating).setScale(1, RoundingMode.HALF_UP) : BigDecimal.valueOf(5.0));
        return overview;
    }

    @Override
    public List<Map<String, Object>> getMerchantOrderTrend(Long merchantId) {
        return orderInfoMapper.selectTodayOrderTrendByMerchant(merchantId);
    }

    @Override
    public List<Map<String, Object>> getMerchantWeeklyRevenue(Long merchantId) {
        return orderInfoMapper.selectWeeklyRevenueByMerchant(merchantId);
    }

    @Override
    public List<Map<String, Object>> getMerchantCategorySales(Long merchantId) {
        return foodMapper.selectCategorySalesByMerchant(merchantId);
    }

    @Override
    public List<Map<String, Object>> getMerchantOrderStatus(Long merchantId) {
        return orderInfoMapper.selectOrderStatusCountByMerchant(merchantId);
    }

    @Override
    public List<Map<String, Object>> getMerchantHotFoods(Long merchantId) {
        return foodMapper.selectHotFoodRankByMerchant(merchantId, 10);
    }

    @Override
    public List<Map<String, Object>> getMerchantRecentReviews(Long merchantId) {
        List<Review> reviews = reviewMapper.selectRecentByMerchant(merchantId, 5);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Review r : reviews) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("rating", r.getRating());
            map.put("content", r.getContent());
            map.put("reply", r.getReply());
            map.put("userNickname", r.getUserNickname());
            map.put("userAvatar", r.getUserAvatar());
            map.put("createTime", r.getCreateTime());
            result.add(map);
        }
        return result;
    }
}
