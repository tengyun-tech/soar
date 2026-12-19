package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.soar.system.domain.SysOrg;
import com.soar.system.service.ISysOrgService;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;

import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 系统机构 Controller
 *
 * @author admin
 * @date 2026/03/28 09:52
 */
@RestController
@RequestMapping("/system/org")
@Tag(name = "系统机构")
public class SysOrgController extends SecurityController {

    private final ISysOrgService sysOrgService;

    public SysOrgController(ISysOrgService sysOrgService) {
        this.sysOrgService = sysOrgService;
    }

    /**
     * 查询系统机构列表
     *
     * @param orgCode  机构编码
     * @param orgName  机构名称
     * @param parentId 上级机构
     * @param level    层级，从1开始
     * @param status   启用/禁用
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @PreAuthorize("hasAuthority('system:org:list')")
    @GetMapping("/list")
    @Operation(summary = "查询系统机构列表", parameters = {
            @Parameter(name = "orgCode", description = "机构编码"),
            @Parameter(name = "orgName", description = "机构名称"),
            @Parameter(name = "parentId", description = "上级机构"),
            @Parameter(name = "level", description = "层级，从1开始"),
            @Parameter(name = "status", description = "启用/禁用")})
    public TypedResult<TypedListData<SysOrg>> list(
            @RequestParam(value = "orgCode", required = false) String orgCode,
            @RequestParam(value = "orgName", required = false) String orgName,
            @RequestParam(value = "parentId", required = false) Long parentId,
            @RequestParam(value = "level", required = false) Integer level,
            @RequestParam(value = "status", required = false) Integer status) {
        startPage();
        if (orgName != null && Pattern.compile("^\\d+$").matcher(orgName).matches()) {
            orgCode = orgName;
            orgName = "";
        }
        List<SysOrg> list = sysOrgService.selectList(orgCode, orgName, parentId, level, status);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取系统机构详情
     *
     * @param id 系统机构ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:org:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取系统机构详情", parameters = {
            @Parameter(name = "id", description = "系统机构ID")
    })
    public TypedResult<SysOrg> byid(@RequestParam("id") Long id) {
        return TypedResult.success(sysOrgService.selectById(id));
    }

    /**
     * 新增系统机构
     *
     * @param sysOrg 系统机构
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @Log(title = "系统机构", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:org:add')")
    @PostMapping("/add")
    @Operation(summary = "新增系统机构")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysOrg sysOrg) {
        sysOrg.setCreatedBy(getUserId());
        sysOrg.setCreatedAt(new Date());
        boolean success = sysOrgService.insert(sysOrg);
        return success
                ? TypedResult.success("新增系统机构成功", true)
                : TypedResult.error("新增系统机构失败", false);
    }

    /**
     * 保存编辑系统机构
     *
     * @param sysOrg 系统机构
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @Log(title = "系统机构", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:org:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑系统机构")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysOrg sysOrg) {
        sysOrg.setUpdatedBy(getUserId());
        sysOrg.setUpdatedAt(new Date());
        boolean success = sysOrgService.update(sysOrg);
        return success
                ? TypedResult.success("修改系统机构成功！", true)
                : TypedResult.error("修改系统机构失败", false);
    }

    /**
     * 删除系统机构
     *
     * @param ids 系统机构ID
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @Log(title = "系统机构", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:org:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除系统机构", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysOrgService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除系统机构成功", true)
                : TypedResult.error("删除系统机构失败", false);
    }
}
