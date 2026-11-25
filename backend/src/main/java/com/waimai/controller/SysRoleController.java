package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.SysRole;
import com.waimai.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统角色控制器
 * 管理角色的增删改查及菜单权限分配
 */
@RestController
@RequestMapping("/api/sys-role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 获取所有角色列表
     */
    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        List<SysRole> roles = sysRoleService.listAll();
        return Result.success(roles);
    }

    /**
     * 新增角色
     */
    @PostMapping("/save")
    public Result<String> save(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success();
    }

    /**
     * 更新角色
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody SysRole role) {
        sysRoleService.update(role);
        return Result.success();
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        sysRoleService.deleteById(id);
        return Result.success();
    }

    /**
     * 为角色分配菜单权限
     */
    @PostMapping("/assign-menus")
    public Result<String> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        @SuppressWarnings("unchecked")
        List<Integer> menuIdInts = (List<Integer>) params.get("menuIds");
        List<Long> menuIds = menuIdInts.stream().map(Long::valueOf).toList();
        sysRoleService.assignMenus(roleId, menuIds);
        return Result.success();
    }

    /**
     * 获取角色已分配的菜单ID列表
     */
    @GetMapping("/{id}/menus")
    public Result<List<Long>> getMenuIds(@PathVariable Long id) {
        List<Long> menuIds = sysRoleService.getMenuIds(id);
        return Result.success(menuIds);
    }
}
