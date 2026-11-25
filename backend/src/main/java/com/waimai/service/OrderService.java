package com.waimai.service;

import com.waimai.common.PageResult;
import com.waimai.entity.OrderInfo;

import java.util.List;
import java.util.Map;

/**
 * 订单 Service 接口
 */
public interface OrderService {

    /** 分页查询订单列表（支持用户、商家、状态、订单号、日期范围筛选） */
    PageResult<OrderInfo> list(Integer pageNum, Integer pageSize, Long userId, Long merchantId, Integer status, String orderNo, String startDate, String endDate);

    /** 根据ID获取订单详情（含订单明细） */
    OrderInfo getById(Long id);

    /** 更新订单状态 */
    void updateStatus(Long id, Integer status);

    /** 微信端：查询用户订单列表 */
    List<OrderInfo> wxList(Long userId, Integer status);

    /** 微信端：创建订单并立即支付（验证支付密码 + 扣余额） */
    OrderInfo createOrder(Long userId, Long merchantId, Long addressId, String remark, Long userCouponId, String payPassword);

    /** 微信端：取消订单（已支付的退回余额） */
    void cancelOrder(Long id, String cancelReason);

    /** 微信端：支付待支付订单（验证支付密码 + 扣余额） */
    void payOrder(Long id, String payPassword);

    /** 微信端：获取订单详情（含订单明细） */
    OrderInfo getWxOrderDetail(Long id);
}
