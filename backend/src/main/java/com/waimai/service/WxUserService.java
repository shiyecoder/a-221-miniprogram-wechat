package com.waimai.service;

import com.waimai.common.PageResult;
import com.waimai.entity.BalanceRecord;
import com.waimai.entity.WxUser;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 微信用户 Service 接口
 */
public interface WxUserService {

    /** 微信登录（模拟，通过手机号登录） */
    Map<String, Object> wxLogin(String phone, String nickname, String avatar);

    /** 根据ID获取用户信息 */
    WxUser getById(Long id);

    /** 更新用户信息 */
    void update(WxUser wxUser);

    /** 分页查询微信用户列表（支持昵称和手机号筛选） */
    PageResult<WxUser> listPage(Integer pageNum, Integer pageSize, String nickname, String phone);

    /** 更新用户状态（启用/禁用） */
    void updateStatus(Long id, Integer status);

    /** 设置/修改支付密码 */
    void setPayPassword(Long userId, String payPassword);

    /** 验证支付密码 */
    boolean verifyPayPassword(Long userId, String payPassword);

    /** 充值余额 */
    void recharge(Long userId, BigDecimal amount, String payPassword);

    /** 消费扣款（下单支付） */
    void deduct(Long userId, BigDecimal amount, Long orderId);

    /** 退款（取消订单退回余额） */
    void refund(Long userId, BigDecimal amount, Long orderId);

    /** 查询余额变动记录 */
    List<BalanceRecord> getBalanceRecords(Long userId);
}
