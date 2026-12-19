package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.system.domain.SysDiskFile;
import com.soar.system.service.ISysDiskFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 系统文件 Controller
 *
 * @author Tengyun Tech
 * @date 2023/05/27 10:31
 */
@RestController
@RequestMapping("/system/file")
@Tag(name = "系统文件")
public class SysDiskFileController extends SecurityController {

    private final ISysDiskFileService sysDiskFileService;

    public SysDiskFileController(ISysDiskFileService sysDiskFileService) {
        this.sysDiskFileService = sysDiskFileService;
    }

    /**
     * 查询系统文件列表
     *
     * @param folder   所属目录ID
     * @param cate     文件分组, disk-网络硬盘,tmp-临时
     * @param title    文件标题
     * @param fileName 文件名称
     * @param suffix   文件类型
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2023/05/27 10:31
     */
    @PreAuthorize("hasAuthority('system:file:list')")
    @PostMapping("/list")
    @Operation(summary = "查询系统文件列表", parameters = {@Parameter(name = "folder", description = "所属目录ID"), @Parameter(name = "cate", description = "文件分组, disk-网络硬盘,tmp-临时"), @Parameter(name = "title", description = "文件标题"), @Parameter(name = "fileName", description = "文件名称"), @Parameter(name = "suffix", description = "文件类型")})
    public TypedResult<TypedListData<SysDiskFile>> list(Long folder, String cate, String title, String fileName, String suffix) {
        startPage();
        List<SysDiskFile> list = sysDiskFileService.selectList(folder, cate, title, fileName, suffix);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 新增系统文件
     *
     * @param sysDiskFile 系统文件
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2023/05/27 10:31
     */
    @Log(title = "系统文件", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:file:add')")
    @PostMapping("/add")
    @Operation(summary = "新增系统文件")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysDiskFile sysDiskFile) {
        sysDiskFile.setCreatedBy(getUserId());
        sysDiskFile.setCreatedAt(new Date());
        boolean success = sysDiskFileService.insert(sysDiskFile);
        return success
                ? TypedResult.success("新增系统文件成功", true)
                : TypedResult.error("新增系统文件失败", false);
    }

    /**
     * 保存编辑系统文件
     *
     * @param sysDiskFile 系统文件
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2023/05/27 10:31
     */
    @Log(title = "系统文件", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:file:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑系统文件")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysDiskFile sysDiskFile) {
        sysDiskFile.setUpdatedBy(getUserId());
        sysDiskFile.setUpdatedAt(new Date());
        boolean success = sysDiskFileService.update(sysDiskFile);
        return success
                ? TypedResult.success("修改系统文件成功！", true)
                : TypedResult.error("修改系统文件失败", false);
    }

    /**
     * 删除系统文件
     *
     * @param uids 系统文件ID
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2023/05/27 10:31
     */
    @Log(title = "系统文件", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:file:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除系统文件", parameters = {@Parameter(name = "uids", description = "id列表，逗号分隔", required = true)})
    public TypedResult<Boolean> remove(@RequestParam("ids") Long[] ids) {
        boolean success = sysDiskFileService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除系统文件成功", true)
                : TypedResult.error("删除系统文件失败", false);
    }
}
