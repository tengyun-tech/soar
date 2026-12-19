package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.system.domain.SysApp;
import com.soar.system.service.ISysAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 应用程序 Controller
 *
 * @author teyu
 * @date 2022-06-29
 */
@RestController
@RequestMapping("/system/app")
@Tag(name = "应用管理")
public class SysAppController extends SecurityController {

    private final ISysAppService sysAppService;

    public SysAppController(ISysAppService sysAppService) {
        this.sysAppService = sysAppService;
    }

    /**
     * 查询应用程序列表
     */
    @PreAuthorize("hasAuthority('system:app:list')")
    @GetMapping("/list")
    @Operation(summary = "查询应用程序列表")
    public TypedResult<TypedListData<SysApp>> list(SysApp sysApp) {
        startPage();
        List<SysApp> list = sysAppService.selectList(sysApp);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }


    /**
     * 新增应用程序
     *
     * @param sysApp 应用程序
     * @return 操作结果
     */
    @Log(title = "应用程序", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:app:add')")
    @PostMapping("/add")
    @Operation(summary = "新增应用程序")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysApp sysApp) {
        boolean success = sysAppService.insert(sysApp);
        return success
                ? TypedResult.success("新增应用程序成功", true)
                : TypedResult.error("新增应用程序失败", false);
    }

    /**
     * 保存编辑应用程序
     *
     * @param sysApp 应用程序
     * @return 操作结果
     */
    @Log(title = "应用程序", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:app:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑应用程序")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysApp sysApp) {
        boolean success = sysAppService.update(sysApp);
        return success
                ? TypedResult.success("修改应用程序成功！", true)
                : TypedResult.error("修改应用程序失败", false);
    }

    /**
     * 删除应用程序
     *
     * @param ids 应用程序ID
     * @return 操作结果
     */
    @Log(title = "应用程序", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:app:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除应用程序", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(@RequestParam("ids") Long[] ids) {
        boolean success = sysAppService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除应用程序成功", true)
                : TypedResult.error("删除应用程序失败", false);
    }

    /**
     * 生成公钥私钥对
     *
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/2/3 19:03
     */
    @GetMapping("/genkey")
    @Operation(summary = "生成公钥私钥对")
    public TypedResult<Map<String, String>> genkey() {
        return TypedResult.success(sysAppService.genkey());
    }
}
