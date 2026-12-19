package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.system.domain.SysMenuAccess;
import com.soar.system.service.ISysMenuAccessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 菜单访问 Controller
 *
 * @author Tengyun Tech
 * @date 2024/02/06 20:55
 */
@RestController
@RequestMapping("/system/menuaccess")
@Tag(name = "菜单访问")
public class SysMenuAccessController extends SecurityController {

    private final ISysMenuAccessService sysMenuAccessService;

    public SysMenuAccessController(ISysMenuAccessService sysMenuAccessService) {
        this.sysMenuAccessService = sysMenuAccessService;
    }

    /**
     * 查询菜单访问列表
     *
     * @param userId  用户
     * @param menuId 菜单UID
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2024/02/06 20:55
     */
//    @PreAuthorize("hasAuthority('system:menuaccess:list')")
    @GetMapping("/list")
    @Operation(summary = "查询菜单访问列表", parameters = {
            @Parameter(name = "userId", description = "用户"),
            @Parameter(name = "menuId", description = "菜单UID")
    })
    public TypedResult<TypedListData<SysMenuAccess>> list(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "menuId", required = false) Long menuId) {
        startPage();
        List<SysMenuAccess> list = sysMenuAccessService.selectList(userId, menuId);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取菜单访问详情
     *
     * @param id 菜单访问ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
//    @PreAuthorize("hasAuthority('system:menuaccess:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取菜单访问详情", parameters = {
            @Parameter(name = "id", description = "菜单访问ID")
    })
    public TypedResult<SysMenuAccess> byid(@RequestParam("id") Long id) {
        return TypedResult.success(sysMenuAccessService.selectById(id));
    }

    /**
     * 新增菜单访问
     *
     * @param sysMenuAccess 菜单访问
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2024/02/06 20:55
     */
    @Log(title = "菜单访问", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @Operation(summary = "新增菜单访问")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysMenuAccess sysMenuAccess) {
        sysMenuAccess.setCreatedBy(getUserId());
        sysMenuAccess.setCreatedAt(new Date());
        sysMenuAccess.setUserId(getUserId());
        boolean success = sysMenuAccessService.insert(sysMenuAccess);
        return success
                ? TypedResult.success("新增菜单访问成功", true)
                : TypedResult.error("新增菜单访问失败", false);
    }

    /**
     * 保存编辑菜单访问
     *
     * @param sysMenuAccess 菜单访问
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2024/02/06 20:55
     */
    @Log(title = "菜单访问", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    @Operation(summary = "保存编辑菜单访问")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysMenuAccess sysMenuAccess) {
        sysMenuAccess.setUpdatedBy(getUserId());
        sysMenuAccess.setUpdatedAt(new Date());
        boolean success = sysMenuAccessService.update(sysMenuAccess);
        return success
                ? TypedResult.success("修改菜单访问成功！", true)
                : TypedResult.error("修改菜单访问失败", false);
    }

    /**
     * 删除菜单访问
     *
     * @param ids 菜单访问ID
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2024/02/06 20:55
     */
    @Log(title = "菜单访问", businessType = BusinessType.DELETE)
//    @PreAuthorize("hasAuthority('system:menuaccess:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除菜单访问", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysMenuAccessService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除菜单访问成功", true)
                : TypedResult.error("删除菜单访问失败", false);
    }

    /**
     * 查询当前用户使用最频繁的菜单
     *
     * @return java.util.List<com.soar.system.domain.SysMenuAccess>
     * @author Tengyun Tech
     * @date 2024/2/7 01:06
     */
    @Log(title = "菜单访问", businessType = BusinessType.DELETE)
//    @PreAuthorize("hasAuthority('system:menuaccess:list')")
    @GetMapping("/frequently")
    @Operation(summary = "删除菜单访问")
    public TypedResult<List<SysMenuAccess>> frequently() {
        return TypedResult.success(sysMenuAccessService.frequently(getUserId()));
    }
}
