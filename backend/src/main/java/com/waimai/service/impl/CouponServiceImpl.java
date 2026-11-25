package com.waimai.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waimai.common.PageResult;
import com.waimai.entity.Coupon;
import com.waimai.entity.UserCoupon;
import com.waimai.mapper.CouponMapper;
import com.waimai.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 优惠券 Service 实现类
 */
@Service
public class CouponServiceImpl implements CouponService {

    @Autowired
    private CouponMapper couponMapper;

    @Override
    public PageResult<Coupon> list(Integer pageNum, Integer pageSize, Long merchantId, String name, Integer type, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Coupon> list = couponMapper.selectList(merchantId, name, type, status);
        PageInfo<Coupon> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Override
    public void save(Coupon coupon) {
        // 剩余数量默认等于总数量
        if (coupon.getRemainCount() == null) {
            coupon.setRemainCount(coupon.getTotalCount());
        }
        if (coupon.getStatus() == null) {
            coupon.setStatus(1);
        }
        couponMapper.insert(coupon);
    }

    @Override
    public void update(Coupon coupon) {
        couponMapper.update(coupon);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        couponMapper.updateStatus(id, status);
    }

    @Override
    public List<Coupon> wxList(Long merchantId) {
        return couponMapper.selectAvailable(merchantId);
    }

    @Override
    @Transactional
    public void receive(Long userId, Long couponId) {
        // 检查是否已领取
        int count = couponMapper.countUserCoupon(userId, couponId);
        if (count > 0) {
            throw new RuntimeException("您已领取过该优惠券");
        }
        // 检查优惠券是否还有剩余
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            throw new RuntimeException("优惠券不存在或已禁用");
        }
        if (coupon.getRemainCount() <= 0) {
            throw new RuntimeException("优惠券已领完");
        }
        // 减少优惠券剩余数量
        int rows = couponMapper.decreaseRemainCount(couponId);
        if (rows == 0) {
            throw new RuntimeException("领取失败，优惠券已领完");
        }
        // 创建用户优惠券记录
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0);
        couponMapper.insertUserCoupon(userCoupon);
    }

    @Override
    public List<UserCoupon> myCoupons(Long userId, Integer status) {
        return couponMapper.selectUserCoupons(userId, status);
    }

    @Override
    public void deleteById(Long id) {
        couponMapper.deleteById(id);
    }
}
