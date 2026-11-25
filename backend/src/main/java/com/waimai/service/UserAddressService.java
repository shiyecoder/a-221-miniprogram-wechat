package com.waimai.service;

import com.waimai.entity.UserAddress;
import java.util.List;

/**
 * 用户收货地址 Service 接口
 */
public interface UserAddressService {

    /** 查询用户地址列表 */
    List<UserAddress> listByUserId(Long userId);

    /** 新增地址 */
    void save(UserAddress address);

    /** 更新地址 */
    void update(UserAddress address);

    /** 删除地址 */
    void deleteById(Long id);

    /** 设置默认地址 */
    void setDefault(Long userId, Long id);
}
