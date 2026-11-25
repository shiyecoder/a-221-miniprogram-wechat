package com.waimai.mapper;

import com.waimai.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统角色 Mapper 接口
 */
@Mapper
public interface SysRoleMapper {

    /** 查询所有角色 */
    List<SysRole> selectAll();

    /** 根据ID查询角色 */
    SysRole selectById(@Param("id") Long id);

    /** 新增角色 */
    int insert(SysRole role);

    /** 更新角色 */
    int update(SysRole role);

    /** 删除角色 */
    int deleteById(@Param("id") Long id);

    /** 根据角色ID查询关联的菜单ID列表 */
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    /** 删除角色的所有菜单关联 */
    int deleteRoleMenusByRoleId(@Param("roleId") Long roleId);

    /** 批量插入角色菜单关联 */
    int insertRoleMenus(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);
}
