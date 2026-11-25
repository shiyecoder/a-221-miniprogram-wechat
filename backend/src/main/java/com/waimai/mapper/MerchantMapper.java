package com.waimai.mapper;

import com.waimai.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 商家 Mapper 接口
 */
@Mapper
public interface MerchantMapper {

    /** 分页查询商家列表（支持名称搜索和状态筛选） */
    List<Merchant> selectList(@Param("name") String name, @Param("status") Integer status);

    /** 根据ID查询商家 */
    Merchant selectById(@Param("id") Long id);

    /** 根据用户ID查询商家 */
    Merchant selectByUserId(@Param("userId") Long userId);

    /** 新增商家 */
    int insert(Merchant merchant);

    /** 更新商家信息 */
    int update(Merchant merchant);

    /** 更新商家状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 微信端：查询正常营业的商家列表 */
    List<Merchant> selectWxList(@Param("name") String name);

    /** 统计商家总数 */
    int countTotal();

    /** 更新商家月销量 */
    int updateMonthlySales(@Param("id") Long id, @Param("increment") Integer increment);
}
