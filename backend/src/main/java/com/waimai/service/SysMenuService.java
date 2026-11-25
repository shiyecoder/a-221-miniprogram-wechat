package com.waimai.service;

import com.waimai.entity.SysMenu;
import java.util.List;

/**
 * 系统菜单 Service 接口
 */
public interface SysMenuService {

    /** 查询所有菜单（树形结构） */
    List<SysMenu> listAll();

    /** 根据角色ID查询菜单（树形结构） */
    List<SysMenu> listByRoleId(Long roleId);

    /** 新增菜单 */
    void save(SysMenu menu);

    /** 更新菜单 */
    void update(SysMenu menu);

    /** 删除菜单 */
    void deleteById(Long id);
}
