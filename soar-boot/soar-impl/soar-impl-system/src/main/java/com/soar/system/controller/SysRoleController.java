package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.auth.utils.SecurityUtil;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.exception.business.BusinessException;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.system.domain.SysRole;
import com.soar.system.service.ISysMenuService;
import com.soar.system.service.ISysRoleService;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色信息
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/system/role")
@Tag(name = "角色管理")
@RequiredArgsConstructor
public class SysRoleController extends SecurityController {
    private final ISysRoleService roleService;
    private final ISysMenuService sysMenuService;

    /**
     * 获取角色列表
     *
     * @param roleName 角色名称
     * @param roleKey  角色KEY
     * @param status   状态
     * @return 角色分页列表
     * @author Tengyun Tech
     * @date 2024/1/30 15:28
     */
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping("/list")
    @Operation(summary = "获取角色列表", parameters = {
            @Parameter(name = "roleName", description = "角色名称"),
            @Parameter(name = "roleKey", description = "角色KEY"),
            @Parameter(name = "status", description = "状态")
    })
    public TypedResult<TypedListData<SysRole>> list(String roleName, String roleKey, Integer status) {
        startPage();
        List<SysRole> list = roleService.selectList(roleName, roleKey, status);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 保存编辑角色信息
     *
     * @param role 角色信息
     * @return 操作结果
     */
    @Log(title = "角色管理", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:role:add')")
    @PostMapping("/add")
    @Operation(summary = "保存编辑角色信息")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysRole role) {
        validate(role);
        role.setCreatedBy(this.getUserId());
        return roleService.insert(role)
                ? TypedResult.success("角色新增成功", true)
                : TypedResult.error("角色新增失败", false);
    }

    /**
     * 保存编辑角色信息
     *
     * @param role 角色信息
     * @return 操作结果
     */
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:role:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑角色信息")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysRole role) {
        validate(role);
        boolean result = roleService.update(role);
        if (result) {
            SecurityUtil.clearCachedAuthorizationInfo();
        }
        return result
                ? TypedResult.success("角色修改成功", true)
                : TypedResult.error("角色修改失败", false);
    }

    /**
     * 唯一验证
     *
     * @param role 验证角色
     */
    private void validate(SysRole role) {
        if (!roleService.checkRoleNameUnique(role.getId(), role.getRoleName())) {
            throw new BusinessException("新增角色'" + role.getRoleName() + "'失败，角色名称已存在");
        } else if (!roleService.checkRoleKeyUnique(role.getId(), role.getRoleKey())) {
            throw new BusinessException("新增角色'" + role.getRoleName() + "'失败，权限字符已存在");
        }

        role.setUpdatedBy(this.getUserId());
    }

    /**
     * 删除角色信息
     *
     * @param ids 角色ID
     * @return 操作结果
     */
    @Log(title = "角色管理", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:role:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除角色信息", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(Long[] ids) {
        boolean result = roleService.deleteByIds(ids);
        if (result) {
            SecurityUtil.clearCachedAuthorizationInfo();
        }
        return result
                ? TypedResult.success("角色删除成功", true)
                : TypedResult.error("角色删除失败", false);
    }

    /**
     * 加载角色菜单列表树
     *
     * @param id 角色id
     * @return 菜单列表
     */
    @PreAuthorize("hasAuthority('system:role:edit')")
    @GetMapping("/roleMenuTreeData")
    @Operation(summary = "加载角色菜单列表树")
    public TypedResult<Map<String, Object>> roleMenuTreeData(Long id) {
        Map<String, Object> map = sysMenuService.roleMenuTreeData(id);
        return TypedResult.success(map);
    }

    /**
     * 校验角色名称
     *
     * @param id       角色ID
     * @param roleName 角色名称
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/1/30 15:28
     */
    @PostMapping("/checkRoleNameUnique")
    @Operation(summary = "校验角色名称", parameters = {
            @Parameter(name = "id", description = "角色ID"),
            @Parameter(name = "roleName", description = "角色名称", required = true)
    })
    public TypedResult<Boolean> checkRoleNameUnique(
            Long id,
            String roleName) {
        return TypedResult.success(roleService.checkRoleNameUnique(id, roleName));
    }

    /**
     * 校验角色权限
     *
     * @param id      角色ID
     * @param roleKey 角色KEY
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/1/30 15:29
     */
    @PostMapping("/checkRoleKeyUnique")
    @Operation(summary = "校验角色权限")
    public TypedResult<Boolean> checkRoleKeyUnique(Long id, String roleKey) {
        return TypedResult.success(roleService.checkRoleKeyUnique(id, roleKey));
    }

    /**
     * 导出角色信息
     *
     * @param roleName 角色名称
     * @param roleKey  角色KEY
     * @param status   状态
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/1/30 15:28
     */
    @Log(title = "角色管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("hasAuthority('system:role:export')")
    @GetMapping("/export")
    @Operation(summary = "导出角色信息", parameters = {
            @Parameter(name = "roleName", description = "角色名称"),
            @Parameter(name = "roleKey", description = "角色KEY"),
            @Parameter(name = "status", description = "状态")
    })
    public TypedResult<Map<String, Object>> export(String roleName, String roleKey, Integer status) {
        startPage();
        List<SysRole> roleList = roleService.selectList(roleName, roleKey, status);
        String fileName = ExcelUtils.exportExcelToFile(roleList, "角色管理", SysRole.class);
        Map<String, Object> map = new HashMap<>(1);
        map.put("fileName", fileName);
        return TypedResult.success(map);
    }
}
