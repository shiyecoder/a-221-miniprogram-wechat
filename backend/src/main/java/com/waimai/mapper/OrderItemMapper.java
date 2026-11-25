package com.waimai.mapper;

import com.waimai.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 订单明细 Mapper 接口
 */
@Mapper
public interface OrderItemMapper {

    /** 批量插入订单明细 */
    int batchInsert(@Param("items") List<OrderItem> items);

    /** 根据订单ID查询订单明细 */
    List<OrderItem> selectByOrderId(@Param("orderId") Long orderId);
}
