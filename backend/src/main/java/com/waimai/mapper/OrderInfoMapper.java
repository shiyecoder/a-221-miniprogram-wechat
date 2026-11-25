package com.waimai.mapper;

import com.waimai.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 订单信息 Mapper 接口
 */
@Mapper
public interface OrderInfoMapper {

    /** 分页查询订单列表（后台，支持用户、商家、状态、订单号、日期范围筛选） */
    List<OrderInfo> selectList(@Param("userId") Long userId,
                               @Param("merchantId") Long merchantId,
                               @Param("status") Integer status,
                               @Param("orderNo") String orderNo,
                               @Param("startDate") String startDate,
                               @Param("endDate") String endDate);

    /** 根据ID查询订单详情（含商家信息） */
    OrderInfo selectById(@Param("id") Long id);

    /** 新增订单 */
    int insert(OrderInfo orderInfo);

    /** 更新订单状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 取消订单（含取消原因和时间） */
    int cancelOrder(@Param("id") Long id, @Param("cancelReason") String cancelReason);

    /** 支付订单（更新状态和支付时间） */
    int payOrder(@Param("id") Long id);

    /** 接单（更新状态和接单时间） */
    int acceptOrder(@Param("id") Long id);

    /** 配送（更新状态和配送时间） */
    int deliverOrder(@Param("id") Long id);

    /** 完成订单（更新状态和完成时间） */
    int finishOrder(@Param("id") Long id);

    /** 微信端：查询用户订单列表 */
    List<OrderInfo> selectByUserId(@Param("userId") Long userId, @Param("status") Integer status);

    /** 统计今日订单数 */
    int countTodayOrders();

    /** 统计今日营业额 */
    BigDecimal sumTodayRevenue();

    /** 按小时统计今日订单趋势 */
    List<Map<String, Object>> selectTodayOrderTrend();

    /** 按天统计本周营业额 */
    List<Map<String, Object>> selectWeeklyRevenue();

    /** 统计各状态订单数量 */
    List<Map<String, Object>> selectOrderStatusCount();

    /** 微信端：查询订单详情（含商家信息） */
    OrderInfo selectWxOrderDetail(@Param("id") Long id);

    /** 商家端：统计今日订单数 */
    int countTodayOrdersByMerchant(@Param("merchantId") Long merchantId);

    /** 商家端：统计今日营业额 */
    BigDecimal sumTodayRevenueByMerchant(@Param("merchantId") Long merchantId);

    /** 商家端：按小时统计今日订单趋势 */
    List<Map<String, Object>> selectTodayOrderTrendByMerchant(@Param("merchantId") Long merchantId);

    /** 商家端：按天统计本周营业额 */
    List<Map<String, Object>> selectWeeklyRevenueByMerchant(@Param("merchantId") Long merchantId);

    /** 商家端：统计各状态订单数量 */
    List<Map<String, Object>> selectOrderStatusCountByMerchant(@Param("merchantId") Long merchantId);

    /** 商家端：统计待处理订单数（待接单） */
    int countPendingOrdersByMerchant(@Param("merchantId") Long merchantId);
}
