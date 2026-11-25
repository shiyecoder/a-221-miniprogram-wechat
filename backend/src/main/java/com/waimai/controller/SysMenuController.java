package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.SysMenu;
import com.waimai.service.SysMenuService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统菜单控制器
 * 管理后台菜单的增删改查及树形结构查询
 */
@RestController
@RequestMapping("/api/sys-menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 获取所有菜单（树形结构）
     */
    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        List<SysMenu> menus = sysMenuService.listAll();
        return Result.success(menus);
    }

    /**
     * 获取当前用户角色对应的菜单（树形结构）
     */
    @GetMapping("/user-menus")
    public Result<List<SysMenu>> userMenus(HttpServletRequest request) {
        Long roleId = (Long) request.getAttribute("roleId");
        List<SysMenu> menus = sysMenuService.listByRoleId(roleId);
        return Result.success(menus);
    }

    /**
     * 新增菜单
     */
    @PostMapping("/save")
    public Result<String> save(@RequestBody SysMenu menu) {
        sysMenuService.save(menu);
        return Result.success();
    }

    /**
     * 更新菜单
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody SysMenu menu) {
        sysMenuService.update(menu);
        return Result.success();
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        sysMenuService.deleteById(id);
        return Result.success();
    }
}
