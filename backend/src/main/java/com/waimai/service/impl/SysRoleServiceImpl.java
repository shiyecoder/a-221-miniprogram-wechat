package com.waimai.service.impl;

import com.waimai.entity.SysRole;
import com.waimai.mapper.SysRoleMapper;
import com.waimai.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 系统角色 Service 实现类
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Override
    public List<SysRole> listAll() {
        return sysRoleMapper.selectAll();
    }

    @Override
    public void save(SysRole role) {
        sysRoleMapper.insert(role);
    }

    @Override
    public void update(SysRole role) {
        sysRoleMapper.update(role);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        // 先删除该角色的菜单关联，再删除角色
        sysRoleMapper.deleteRoleMenusByRoleId(id);
        sysRoleMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除原有关联
        sysRoleMapper.deleteRoleMenusByRoleId(roleId);
        // 再批量插入新的关联
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMapper.insertRoleMenus(roleId, menuIds);
        }
    }

    @Override
    public List<Long> getMenuIds(Long roleId) {
        return sysRoleMapper.selectMenuIdsByRoleId(roleId);
    }
}
