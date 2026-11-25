package com.waimai.service;

import com.waimai.common.PageResult;
import com.waimai.entity.Merchant;

import java.util.List;

/**
 * 商家 Service 接口
 */
public interface MerchantService {

    /** 分页查询商家列表 */
    PageResult<Merchant> list(Integer pageNum, Integer pageSize, String name, Integer status);

    /** 根据ID获取商家详情 */
    Merchant getById(Long id);

    /** 新增商家 */
    void save(Merchant merchant);

    /** 更新商家 */
    void update(Merchant merchant);

    /** 更新商家状态 */
    void updateStatus(Long id, Integer status);

    /** 微信端：获取商家列表 */
    List<Merchant> wxList(String name);

    /** 根据用户ID获取商家 */
    Merchant getByUserId(Long userId);
}
