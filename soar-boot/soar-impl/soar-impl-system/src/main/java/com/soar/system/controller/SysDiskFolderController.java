package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.system.domain.SysDiskFolder;
import com.soar.system.service.ISysDiskFolderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 系统文件目录 Controller
 *
 * @author apple
 * @date 2023/05/27 10:31
 */
@RestController
@RequestMapping("/system/folder")
@Tag(name = "系统文件目录")
public class SysDiskFolderController extends SecurityController {

    private final ISysDiskFolderService sysDiskFolderService;

    public SysDiskFolderController(ISysDiskFolderService sysDiskFolderService) {
        this.sysDiskFolderService = sysDiskFolderService;
    }

    /**
     * 查询系统文件目录列表
     *
     * @param pid  上级目录
     * @param name 目录名称
     * @return 操作结果
     * @author apple
     * @date 2023/05/27 10:31
     */
    @PreAuthorize("hasAuthority('system:folder:list')")
    @PostMapping("/list")
    @Operation(summary = "查询系统文件目录列表", parameters = {
            @Parameter(name = "pid", description = "上级目录"),
            @Parameter(name = "name", description = "目录名称")
    })
    public TypedResult<TypedListData<SysDiskFolder>> list(
            Long pid,
            String name) {
        startPage();
        List<SysDiskFolder> list = sysDiskFolderService.selectList(pid, name);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 新增系统文件目录
     *
     * @param sysDiskFolder 系统文件目录
     * @return 操作结果
     * @author apple
     * @date 2023/05/27 10:31
     */
    @Log(title = "系统文件目录", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:folder:add')")
    @PostMapping("/add")
    @Operation(summary = "新增系统文件目录")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysDiskFolder sysDiskFolder) {
        sysDiskFolder.setCreatedBy(getUserId());
        sysDiskFolder.setCreatedAt(new Date());
        boolean success = sysDiskFolderService.insert(sysDiskFolder);
        return success
                ? TypedResult.success("新增系统文件目录成功", true)
                : TypedResult.error("新增系统文件目录失败", false);
    }

    /**
     * 保存编辑系统文件目录
     *
     * @param sysDiskFolder 系统文件目录
     * @return 操作结果
     * @author apple
     * @date 2023/05/27 10:31
     */
    @Log(title = "系统文件目录", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:folder:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑系统文件目录")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysDiskFolder sysDiskFolder) {
        sysDiskFolder.setUpdatedBy(getUserId());
        sysDiskFolder.setUpdatedAt(new Date());
        boolean success = sysDiskFolderService.update(sysDiskFolder);
        return success
                ? TypedResult.success("修改系统文件目录成功！", true)
                : TypedResult.error("修改系统文件目录失败", false);
    }

    /**
     * 删除系统文件目录
     *
     * @param uids 系统文件目录ID
     * @return 操作结果
     * @author apple
     * @date 2023/05/27 10:31
     */
    @Log(title = "系统文件目录", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:folder:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除系统文件目录", parameters = {
            @Parameter(name = "uids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysDiskFolderService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除系统文件目录成功", true)
                : TypedResult.error("删除系统文件目录失败", false);
    }
}
