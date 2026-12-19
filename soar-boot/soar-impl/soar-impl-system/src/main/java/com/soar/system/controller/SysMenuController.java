package com.soar.system.controller;

import com.github.pagehelper.PageHelper;
import com.soar.auth.controller.SecurityController;
import com.soar.auth.utils.SecurityUtil;
import com.soar.common.model.TreeData;
import com.soar.common.model.TypedResult;
import com.soar.core.exception.business.BusinessException;
import com.soar.util.StringUtils;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.system.domain.SysMenu;
import com.soar.system.domain.SysUser;
import com.soar.system.domain.SysUserSetting;
import com.soar.system.service.ISysMenuService;
import com.soar.system.service.ISysUserSettingService;
import com.soar.system.vo.MenuVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单信息
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/system/menu")
@Tag(name = "资源菜单")
@RequiredArgsConstructor
public class SysMenuController extends SecurityController {
    private final ISysMenuService sysMenuService;
    private final ISysUserSettingService sysUserSettingService;

    /**
     * 加载所有菜单列表树
     *
     * @return 菜单树形列表
     */
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("/menuTreeTableData")
    @Operation(summary = "加载所有菜单列表树")
    public TypedResult<List<SysMenu>> menuTreeTableData(String menuName) {
        return TypedResult.success(sysMenuService.menuTreeTableData(menuName));
    }

    /**
     * 加载所有菜单树
     *
     * @return 菜单树
     */
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("/menuTreeData")
    @Operation(summary = "加载所有菜单树")
    public TypedResult<List<TreeData>> menuTreeData() {
        return TypedResult.success(sysMenuService.menuTreeData());
    }

    /**
     * 加载所有菜单树，不含按钮
     *
     * @return 所有菜单树，不含按钮
     */
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("/menuTreeSelectData")
    @Operation(summary = "加载所有菜单树，不含按钮")
    public TypedResult<List<TreeData>> menuTreeSelectData() {
        return TypedResult.success(sysMenuService.menuTreeSelectData());
    }

    /**
     * 添加菜单信息
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    @Log(title = "菜单管理", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:menu:add')")
    @PostMapping("/add")
    @Operation(summary = "添加菜单信息")
    public TypedResult<SysMenu> addSave(@Validated(AddGroup.class) SysMenu menu) {
        menu.setCreatedBy(this.getUserId());
        menu.setUpdatedBy(menu.getCreatedBy());
        boolean result = sysMenuService.insert(menu);
        if (result) {
            SecurityUtil.clearCachedAuthorizationInfo();
        }
        return result
                ? TypedResult.success("菜单新增成功", menu)
                : TypedResult.error("菜单新增失败", menu);
    }

    /**
     * 修改保存菜单
     *
     * @param menu 编辑的菜单信息
     * @return 操作结果
     */
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:menu:edit')")
    @PutMapping("/edit")
    @Operation(summary = "修改保存菜单")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysMenu menu) {
        if (!sysMenuService.checkMenuNameUnique(menu.getId(), menu.getParentId(), menu.getMenuName())) {
            throw new BusinessException("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        }
        menu.setUpdatedBy(this.getUserId());
        boolean result = sysMenuService.update(menu);
        if (result) {
            SecurityUtil.clearCachedAuthorizationInfo();
        }
        return result
                ? TypedResult.success("菜单修改成功", true)
                : TypedResult.error("菜单修改失败", false);
    }


    /**
     * 删除菜单
     *
     * @param ids 菜单id
     * @return 操作结果
     */
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:menu:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除菜单", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔"),
    })
    public TypedResult<Boolean> remove(Long[] ids) {
        if (ids != null && ids.length > 0) {
            sysMenuService.deleteByIds(ids);
        }
        return TypedResult.success("菜单删除成功", true);
    }

    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("info")
    @Operation(summary = "查询菜单信息", parameters = {
            @Parameter(name = "id", description = "ID"),
    })
    public TypedResult<SysMenu> info(Long id) {
        if (id != null) {
            return TypedResult.success(sysMenuService.selectById(id));
        }
        return TypedResult.success(null);
    }

    /**
     * 校验菜单名称
     *
     * @param id       菜单ID
     * @param parentId 上级菜单ID
     * @param menuName 菜单名称
     */
    @PostMapping("/checkMenuNameUnique")
    @Operation(summary = "校验菜单名称", parameters = {
            @Parameter(name = "id", description = "菜单ID"),
            @Parameter(name = "parentId", description = "上级菜单ID"),
            @Parameter(name = "menuName", description = "菜单名称", required = true)
    })
    public TypedResult<Boolean> checkMenuNameUnique(Long id, Long parentId, String menuName) {
        return TypedResult.success(sysMenuService.checkMenuNameUnique(id, parentId, menuName));
    }

    /**
     * 收藏菜单
     *
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/2/11 23:43
     */
    @GetMapping("/favMenu")
    @Operation(summary = "收藏菜单")
    public TypedResult<List<MenuVo>> favMenu() {
        List<MenuVo> favMenus = new ArrayList<>();
        SysUserSetting userSetting = sysUserSettingService.selectByUserId(getUserId());
        if (userSetting != null && !StringUtils.isEmpty(userSetting.getFavMenu())) {
            String favMenuStr = userSetting.getFavMenu();
            favMenuStr = "," + favMenuStr + ",";
            SysUser user = getUser();
            Long userId = user.getId();
            if (user.isSuperAdmin()) {
                userId = null;
            }
            List<SysMenu> menus = sysMenuService.selectByUser(userId);
            if (menus != null) {
                for (SysMenu menu : menus) {
                    if (favMenuStr.contains("," + menu.getId() + ",")) {
                        favMenus.add(MenuVo.from(menu));
                    }
                }
            }
        }
        return TypedResult.success(favMenus);
    }

    /**
     * 常用菜单
     *
     * @param quantity 数量
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/2/11 23:44
     */
    @GetMapping("/oftenMenu")
    @Operation(summary = "常用菜单", parameters = {
            @Parameter(name = "quantity", description = "数量")
    })
    public TypedResult<List<MenuVo>> oftenMenu(@RequestParam Integer quantity) {
        List<MenuVo> oftenMenus = new ArrayList<>();
        PageHelper.clearPage();
        List<SysMenu> menus = sysMenuService.selectByFrequency(getUserId(), quantity);
        if (menus != null) {
            for (SysMenu menu : menus) {
                oftenMenus.add(MenuVo.from(menu));
            }
        }
        return TypedResult.success(oftenMenus);
    }

    /**
     * 收藏菜单
     *
     * @param menuId   菜单UID
     * @param menuName 菜单名称
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/2/7 14:36
     */
    @Log(title = "用户设置", businessType = BusinessType.DELETE)
    @PostMapping("/favorite")
    @Operation(summary = "收藏菜单", parameters = {
            @Parameter(name = "menuId", description = "菜单UID"),
            @Parameter(name = "menuName", description = "菜单名称")
    })
    public TypedResult<Boolean> favorite(Long menuId,
                           String menuName) {
        return sysUserSettingService.favorite(getUserId(), menuId, menuName)
                ? TypedResult.success("收藏成功", true)
                : TypedResult.error("收藏失败", false);
    }

    /**
     * 移除收藏
     *
     * @param menuId   菜单ID
     * @param menuName 菜单名称
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/2/7 14:36
     */
    @Log(title = "用户设置", businessType = BusinessType.DELETE)
    @PostMapping("/unfavorite")
    @Operation(summary = "移除收藏", parameters = {
            @Parameter(name = "menuId", description = "菜单ID"),
            @Parameter(name = "menuName", description = "菜单名称")
    })
    public TypedResult<Boolean> unfavorite(Long menuId,
                             String menuName) {
        return sysUserSettingService.unfavorite(getUserId(), menuId, menuName)
                ? TypedResult.success("移除收藏成功", true)
                : TypedResult.error("移除收藏失败", false);
    }
}
