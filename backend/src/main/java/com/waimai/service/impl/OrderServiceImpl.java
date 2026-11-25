package com.waimai.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waimai.common.PageResult;
import com.waimai.entity.*;
import com.waimai.mapper.*;
import com.waimai.service.OrderService;
import com.waimai.service.WxUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 订单 Service 实现类
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private FoodMapper foodMapper;

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private WxUserService wxUserService;

    @Override
    public PageResult<OrderInfo> list(Integer pageNum, Integer pageSize, Long userId, Long merchantId, Integer status, String orderNo, String startDate, String endDate) {
        PageHelper.startPage(pageNum, pageSize);
        List<OrderInfo> list = orderInfoMapper.selectList(userId, merchantId, status, orderNo, startDate, endDate);
        PageInfo<OrderInfo> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Override
    public OrderInfo getById(Long id) {
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order != null) {
            // 查询订单明细
            List<OrderItem> items = orderItemMapper.selectByOrderId(id);
            order.setItems(items);
        }
        return order;
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        switch (status) {
            case 1 -> orderInfoMapper.payOrder(id);            // 待支付→待接单
            case 2 -> orderInfoMapper.acceptOrder(id);         // 待接单→制作中
            case 3 -> orderInfoMapper.deliverOrder(id);        // 制作中→配送中
            case 4 -> orderInfoMapper.finishOrder(id);         // 配送中→已完成
            case 5 -> orderInfoMapper.cancelOrder(id, "管理员取消"); // 任意→已取消
            default -> orderInfoMapper.updateStatus(id, status);
        }
    }

    @Override
    public List<OrderInfo> wxList(Long userId, Integer status) {
        List<OrderInfo> orders = orderInfoMapper.selectByUserId(userId, status);
        List<Long> completedOrderIds = new ArrayList<>();
        for (OrderInfo order : orders) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
            order.setItems(items);
            if (order.getStatus() != null && order.getStatus() == 4) {
                completedOrderIds.add(order.getId());
            }
        }
        if (!completedOrderIds.isEmpty()) {
            List<Long> reviewedIds = reviewMapper.selectReviewedOrderIds(completedOrderIds);
            for (OrderInfo order : orders) {
                if (order.getStatus() != null && order.getStatus() == 4) {
                    order.setReviewed(reviewedIds.contains(order.getId()));
                }
            }
        }
        return orders;
    }

    @Override
    @Transactional
    public OrderInfo createOrder(Long userId, Long merchantId, Long addressId, String remark, Long userCouponId, String payPassword) {
        // 验证支付密码
        if (payPassword == null || payPassword.isEmpty()) {
            throw new RuntimeException("请输入支付密码");
        }
        if (!wxUserService.verifyPayPassword(userId, payPassword)) {
            throw new RuntimeException("支付密码错误");
        }

        // 1. 查询购物车中该商家的菜品
        List<Cart> cartItems = cartMapper.selectByUserIdAndMerchantId(userId, merchantId);
        if (cartItems == null || cartItems.isEmpty()) {
            throw new RuntimeException("购物车为空，无法下单");
        }

        // 2. 获取收货地址
        UserAddress address = userAddressMapper.selectById(addressId);
        if (address == null) {
            throw new RuntimeException("收货地址不存在");
        }

        // 3. 获取商家信息
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null || merchant.getStatus() != 1) {
            throw new RuntimeException("商家不存在或未营业");
        }

        // 4. 计算订单总金额，并构建订单明细
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (Cart cartItem : cartItems) {
            Food food = foodMapper.selectById(cartItem.getFoodId());
            if (food == null || food.getStatus() != 1) {
                throw new RuntimeException("菜品【" + (food != null ? food.getName() : "") + "】已下架");
            }
            if (food.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("菜品【" + food.getName() + "】库存不足");
            }

            OrderItem item = new OrderItem();
            item.setFoodId(food.getId());
            item.setFoodName(food.getName());
            item.setFoodImage(food.getImage());
            item.setPrice(food.getPrice());
            item.setQuantity(cartItem.getQuantity());
            item.setSubtotal(food.getPrice().multiply(new BigDecimal(cartItem.getQuantity())));
            orderItems.add(item);

            totalAmount = totalAmount.add(item.getSubtotal());
        }

        // 5. 计算优惠金额
        BigDecimal couponAmount = BigDecimal.ZERO;
        if (userCouponId != null) {
            // 查询用户优惠券信息，进行抵扣
            List<UserCoupon> userCoupons = couponMapper.selectUserCoupons(userId, 0);
            for (UserCoupon uc : userCoupons) {
                if (uc.getId().equals(userCouponId)) {
                    Coupon coupon = couponMapper.selectById(uc.getCouponId());
                    if (coupon != null && totalAmount.compareTo(coupon.getThreshold()) >= 0) {
                        couponAmount = coupon.getDiscount();
                    }
                    break;
                }
            }
        }

        // 6. 创建订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setMerchantId(merchantId);
        order.setAddressId(addressId);
        order.setContactName(address.getContactName());
        order.setContactPhone(address.getContactPhone());
        order.setDeliveryAddress(address.getAddress());
        order.setTotalAmount(totalAmount);
        order.setDeliveryFee(merchant.getDeliveryFee() != null ? merchant.getDeliveryFee() : BigDecimal.ZERO);
        order.setCouponAmount(couponAmount);
        // 实付金额 = 商品总额 + 配送费 - 优惠金额
        BigDecimal payAmount = totalAmount.add(order.getDeliveryFee()).subtract(couponAmount);
        BigDecimal finalPayAmount = payAmount.compareTo(BigDecimal.ZERO) > 0 ? payAmount : BigDecimal.ZERO;
        order.setPayAmount(finalPayAmount);
        order.setStatus(1); // 直接设为已支付(待接单)
        order.setRemark(remark);
        orderInfoMapper.insert(order);

        // 扣除余额
        if (finalPayAmount.compareTo(BigDecimal.ZERO) > 0) {
            wxUserService.deduct(userId, finalPayAmount, order.getId());
        }
        // 更新支付时间
        orderInfoMapper.payOrder(order.getId());

        // 7. 插入订单明细
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
        }
        orderItemMapper.batchInsert(orderItems);

        // 8. 扣减库存、增加销量
        for (Cart cartItem : cartItems) {
            foodMapper.decreaseStock(cartItem.getFoodId(), cartItem.getQuantity());
            foodMapper.updateSales(cartItem.getFoodId(), cartItem.getQuantity());
        }

        // 9. 更新商家月销量
        int totalQuantity = cartItems.stream().mapToInt(Cart::getQuantity).sum();
        merchantMapper.updateMonthlySales(merchantId, totalQuantity);

        // 10. 清空该商家的购物车
        cartMapper.clearByUserIdAndMerchantId(userId, merchantId);

        // 11. 更新优惠券关联的订单ID
        if (userCouponId != null && couponAmount.compareTo(BigDecimal.ZERO) > 0) {
            couponMapper.useUserCoupon(userCouponId, order.getId());
        }

        order.setItems(orderItems);
        return order;
    }

    @Override
    @Transactional
    public void cancelOrder(Long id, String cancelReason) {
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new RuntimeException("该订单状态不允许取消");
        }
        // 已支付的订单（status=1）需要退款
        if (order.getStatus() == 1 && order.getPayAmount() != null && order.getPayAmount().compareTo(BigDecimal.ZERO) > 0) {
            wxUserService.refund(order.getUserId(), order.getPayAmount(), id);
        }
        orderInfoMapper.cancelOrder(id, cancelReason);
    }

    @Override
    @Transactional
    public void payOrder(Long id, String payPassword) {
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("该订单状态不允许支付");
        }
        // 验证支付密码
        if (payPassword == null || payPassword.isEmpty()) {
            throw new RuntimeException("请输入支付密码");
        }
        if (!wxUserService.verifyPayPassword(order.getUserId(), payPassword)) {
            throw new RuntimeException("支付密码错误");
        }
        // 扣除余额
        if (order.getPayAmount() != null && order.getPayAmount().compareTo(BigDecimal.ZERO) > 0) {
            wxUserService.deduct(order.getUserId(), order.getPayAmount(), id);
        }
        orderInfoMapper.payOrder(id);
    }

    @Override
    public OrderInfo getWxOrderDetail(Long id) {
        OrderInfo order = orderInfoMapper.selectWxOrderDetail(id);
        if (order != null) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(id);
            order.setItems(items);
            if (order.getStatus() != null && order.getStatus() == 4) {
                Review review = reviewMapper.selectByOrderId(id);
                order.setReviewed(review != null);
            }
        }
        return order;
    }

    /**
     * 生成唯一订单编号
     * 格式：时间戳 + UUID后8位
     */
    private String generateOrderNo() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return timestamp + uuid;
    }
}
