package com.waimai.service.impl;

import com.waimai.entity.SysMenu;
import com.waimai.mapper.SysMenuMapper;
import com.waimai.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统菜单 Service 实现类
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Override
    public List<SysMenu> listAll() {
        List<SysMenu> allMenus = sysMenuMapper.selectAll();
        return buildMenuTree(allMenus, 0L);
    }

    @Override
    public List<SysMenu> listByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.selectByRoleId(roleId);
        return buildMenuTree(menus, 0L);
    }

    @Override
    public void save(SysMenu menu) {
        sysMenuMapper.insert(menu);
    }

    @Override
    public void update(SysMenu menu) {
        sysMenuMapper.update(menu);
    }

    @Override
    public void deleteById(Long id) {
        // 检查是否有子菜单
        int childCount = sysMenuMapper.countByParentId(id);
        if (childCount > 0) {
            throw new RuntimeException("该菜单下有子菜单，无法删除");
        }
        sysMenuMapper.deleteById(id);
    }

    /**
     * 构建菜单树形结构
     * @param allMenus 所有菜单列表
     * @param parentId 父菜单ID
     * @return 树形菜单列表
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> allMenus, Long parentId) {
        return allMenus.stream()
                .filter(menu -> parentId.equals(menu.getParentId()))
                .peek(menu -> {
                    List<SysMenu> children = buildMenuTree(allMenus, menu.getId());
                    menu.setChildren(children.isEmpty() ? new ArrayList<>() : children);
                })
                .collect(Collectors.toList());
    }
}
