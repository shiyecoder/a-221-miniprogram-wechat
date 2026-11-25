package com.waimai.mapper;

import com.waimai.entity.WxUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 微信用户 Mapper 接口
 */
@Mapper
public interface WxUserMapper {

    /** 根据手机号查询用户 */
    WxUser selectByPhone(@Param("phone") String phone);

    /** 根据openid查询用户 */
    WxUser selectByOpenid(@Param("openid") String openid);

    /** 根据ID查询用户 */
    WxUser selectById(@Param("id") Long id);

    /** 新增用户 */
    int insert(WxUser wxUser);

    /** 更新用户 */
    int update(WxUser wxUser);

    /** 统计微信用户总数 */
    int countTotal();

    /** 统计今日新增用户数 */
    int countTodayNew();

    /** 查询近30天用户增长趋势 */
    List<Map<String, Object>> selectUserGrowth();

    /** 分页查询微信用户列表（支持昵称和手机号筛选） */
    List<WxUser> selectPageList(@Param("nickname") String nickname, @Param("phone") String phone);

    /** 更新用户状态（启用/禁用） */
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 更新余额 */
    void updateBalance(@Param("id") Long id, @Param("balance") java.math.BigDecimal balance);
}
