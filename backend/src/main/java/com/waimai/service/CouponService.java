package com.waimai.service;

import com.waimai.common.PageResult;
import com.waimai.entity.Coupon;
import com.waimai.entity.UserCoupon;

import java.util.List;

/**
 * 优惠券 Service 接口
 */
public interface CouponService {

    /** 分页查询优惠券列表（支持商家、名称、类型、状态筛选） */
    PageResult<Coupon> list(Integer pageNum, Integer pageSize, Long merchantId, String name, Integer type, Integer status);

    /** 新增优惠券 */
    void save(Coupon coupon);

    /** 更新优惠券 */
    void update(Coupon coupon);

    /** 更新优惠券状态 */
    void updateStatus(Long id, Integer status);

    /** 微信端：查询可领取的优惠券 */
    List<Coupon> wxList(Long merchantId);

    /** 微信端：领取优惠券 */
    void receive(Long userId, Long couponId);

    /** 微信端：查询用户的优惠券 */
    List<UserCoupon> myCoupons(Long userId, Integer status);

    /** 根据ID删除优惠券 */
    void deleteById(Long id);
}
