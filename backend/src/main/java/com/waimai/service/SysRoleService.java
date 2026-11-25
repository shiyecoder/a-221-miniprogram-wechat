package com.waimai.service;

import com.waimai.entity.SysRole;
import java.util.List;

/**
 * 系统角色 Service 接口
 */
public interface SysRoleService {

    /** 查询所有角色 */
    List<SysRole> listAll();

    /** 新增角色 */
    void save(SysRole role);

    /** 更新角色 */
    void update(SysRole role);

    /** 删除角色 */
    void deleteById(Long id);

    /** 为角色分配菜单 */
    void assignMenus(Long roleId, List<Long> menuIds);

    /** 获取角色的菜单ID列表 */
    List<Long> getMenuIds(Long roleId);
}
