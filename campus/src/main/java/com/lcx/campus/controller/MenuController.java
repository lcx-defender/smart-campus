package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.po.Menu;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.enums.MenuStatus;
import com.lcx.campus.service.IMenuService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜单权限管理控制器。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@RestController
@RequestMapping("/menu")
public class MenuController {

    @Resource
    private IMenuService menuService;

    @PreAuthorize("hasAnyAuthority('system:menu:list')")
    @PostMapping("/getMenuTree")
    @Log(title = "获取菜单列表", businessType = BusinessType.QUERY)
    public Result getMenuTree(@RequestBody Menu menu) {
        List<Menu> menus = menuService.selectMenuList(menu);
        return Result.success("菜单树查询成功", menuService.buildMenuTree(menus));
    }

    @PreAuthorize("hasAnyAuthority('system:menu:list')")
    @GetMapping("/treeSelect")
    @Log(title = "获取菜单下拉树列表", businessType = BusinessType.QUERY)
    public Result treeSelect() {
        Menu menu = new Menu();
        menu.setMenuStatus(MenuStatus.NORMAL.getValue());
        List<Menu> menus = menuService.selectMenuList(menu);
        return Result.success("菜单下拉树查询成功", menuService.buildMenuTreeSelect(menus));
    }

    @PreAuthorize("hasAnyAuthority('system:menu:add')")
    @PostMapping("/addMenu")
    public Result addMenu(@Validated @RequestBody Menu menu) {
        if (menuService.checkMenuNameUnique(menu)) {
            menu.setCreateTime(LocalDateTime.now());
            return menuService.save(menu) ? Result.success("新增菜单成功") : Result.fail("新增菜单'" + menu.getMenuName() + "'失败");
        }
        return Result.fail("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
    }

    @PreAuthorize("hasAnyAuthority('system:menu:remove')")
    @DeleteMapping("/delete/{menuId}")
    public Result removeById(@PathVariable Long menuId) {
        menuService.removeMenuById(menuId);
        return Result.success("删除菜单成功");
    }

    @PreAuthorize("hasAnyAuthority('system:menu:edit')")
    @PutMapping("/editMenu")
    public Result edit(@Validated @RequestBody Menu menu) {
        if (menuService.checkMenuNameUnique(menu)) {
            return Result.fail("修改菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
        return menuService.updateById(menu) ? Result.success("修改菜单成功") : Result.fail("修改菜单'" + menu.getMenuName() + "'失败");
    }

    @PreAuthorize("hasAnyAuthority('system:menu:query')")
    @GetMapping("/queryMenu/{menuId}")
    public Result getInfo(@PathVariable Long menuId) {
        return Result.success("菜单详情查询成功", menuService.getById(menuId));
    }
}
