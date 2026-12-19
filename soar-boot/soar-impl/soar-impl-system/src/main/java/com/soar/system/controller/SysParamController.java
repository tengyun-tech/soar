package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.exception.business.BusinessException;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.system.domain.SysParam;
import com.soar.system.service.ISysParamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 参数配置 信息操作处理
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/system/config")
@Tag(name = "参数配置")
public class SysParamController extends SecurityController {

    private final ISysParamService sysParamService;

    public SysParamController(ISysParamService sysParamService) {
        this.sysParamService = sysParamService;
    }

    /**
     * 查询参数配置列表
     *
     * @param config 查询参数
     * @return 查询结果
     */
    @PreAuthorize("hasAuthority('system:config:list')")
    @GetMapping("/list")
    @Operation(summary = "查询参数配置列表")
    public TypedResult<TypedListData<SysParam>> list(SysParam config) {
        startPage();
        List<SysParam> list = sysParamService.selectList(config);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }


    /**
     * 新增参数配置
     *
     * @param config 参数配置
     * @return 操作结果
     */
    @Log(title = "参数管理", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:config:add')")
    @PostMapping("/add")
    @Operation(summary = "新增参数配置")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysParam config) {
        if (!sysParamService.checkKeyUnique(config)) {
            throw new BusinessException("新增参数'" + config.getName() + "'失败，参数键名已存在");
        }
        config.setCreatedBy(this.getUserId());
        boolean success = sysParamService.insert(config);
        return success
                ? TypedResult.success("新增参数成功", true)
                : TypedResult.error("新增参数失败", false);
    }

    /**
     * 保存编辑参数配置
     *
     * @param config 参数配置
     * @return 操作结果
     */
    @Log(title = "参数管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:config:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑参数配置")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysParam config) {
        if (!sysParamService.checkKeyUnique(config)) {
            throw new BusinessException("修改参数'" + config.getName() + "'失败，参数键名已存在");
        }
        config.setUpdatedBy(this.getUserId());
        boolean success = sysParamService.update(config);
        return success
                ? TypedResult.success("修改参数成功！", true)
                : TypedResult.error("修改参数失败", false);
    }

    /**
     * 删除参数配置
     *
     * @param ids 参数配置ID
     * @return 操作结果
     */
    @Log(title = "参数管理", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:config:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除参数配置")
    public TypedResult<Boolean> remove(Long[] ids) {
        boolean success = sysParamService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除参数成功", true)
                : TypedResult.error("删除参数失败", false);
    }


    /**
     * 校验参数键是否唯一
     *
     * @param config 包含id和key
     * @return 结果
     */
    @PostMapping("/checkKeyUnique")
    @Operation(summary = "校验参数键是否唯一")
    public TypedResult<Boolean> checkKeyUnique(SysParam config) {
        return TypedResult.success(sysParamService.checkKeyUnique(config));
    }


    /**
     * 导出参数配置
     *
     * @param config 查询条件
     * @return 结果
     */
    @Log(title = "参数管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("hasAuthority('system:config:export')")
    @GetMapping("/export")
    @Operation(summary = "导出参数配置")
    public TypedResult<Map<String, Object>> export(SysParam config) {
        startPage();
        List<SysParam> list = sysParamService.selectList(config);
        String fileName = ExcelUtils.exportExcelToFile(list, "参数管理", SysParam.class);
        Map<String, Object> map = new HashMap<>(1);
        map.put("fileName", fileName);
        return TypedResult.success(map);
    }

    /**
     * 根据参数键名查询参数值
     *
     * @param code 参数键名
     * @return 结果
     */
    @GetMapping(value = "/code/{code}")
    @Operation(summary = "根据参数键名查询参数值", parameters = {
            @Parameter(name = "code", description = "配置KEY", required = true)
    })
    public TypedResult<String> getcode(
            @PathVariable
            String code) {
        return TypedResult.success(sysParamService.selectByCode(code));
    }
}
