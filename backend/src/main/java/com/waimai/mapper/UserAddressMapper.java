package com.waimai.mapper;

import com.waimai.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户收货地址 Mapper 接口
 */
@Mapper
public interface UserAddressMapper {

    /** 查询用户的地址列表 */
    List<UserAddress> selectByUserId(@Param("userId") Long userId);

    /** 根据ID查询地址 */
    UserAddress selectById(@Param("id") Long id);

    /** 新增地址 */
    int insert(UserAddress address);

    /** 更新地址 */
    int update(UserAddress address);

    /** 删除地址 */
    int deleteById(@Param("id") Long id);

    /** 将用户所有地址设为非默认 */
    int clearDefault(@Param("userId") Long userId);

    /** 设置默认地址 */
    int setDefault(@Param("id") Long id);
}
