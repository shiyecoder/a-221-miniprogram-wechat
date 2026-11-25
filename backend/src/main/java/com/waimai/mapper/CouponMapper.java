package com.waimai.mapper;

import com.waimai.entity.Coupon;
import com.waimai.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 优惠券 Mapper 接口
 */
@Mapper
public interface CouponMapper {

    /** 分页查询优惠券列表（支持商家、名称、类型、状态筛选） */
    List<Coupon> selectList(@Param("merchantId") Long merchantId, @Param("name") String name,
                            @Param("type") Integer type, @Param("status") Integer status);

    /** 根据ID查询优惠券 */
    Coupon selectById(@Param("id") Long id);

    /** 新增优惠券 */
    int insert(Coupon coupon);

    /** 更新优惠券 */
    int update(Coupon coupon);

    /** 更新优惠券状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 减少优惠券剩余数量 */
    int decreaseRemainCount(@Param("id") Long id);

    /** 微信端：查询可领取的优惠券 */
    List<Coupon> selectAvailable(@Param("merchantId") Long merchantId);

    /** 查询用户是否已领取该优惠券 */
    int countUserCoupon(@Param("userId") Long userId, @Param("couponId") Long couponId);

    /** 领取优惠券 */
    int insertUserCoupon(UserCoupon userCoupon);

    /** 查询用户的优惠券列表 */
    List<UserCoupon> selectUserCoupons(@Param("userId") Long userId, @Param("status") Integer status);

    /** 使用优惠券 */
    int useUserCoupon(@Param("id") Long id, @Param("orderId") Long orderId);

    /** 根据ID删除优惠券 */
    void deleteById(@Param("id") Long id);
}
