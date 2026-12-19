package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.system.domain.SysSmsTemplateParams;
import com.soar.system.service.ISysSmsTemplateParamsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统短信模板参数 Controller
 *
 * @author admin
 * @date 2024/09/10 11:35
 */
@RestController
@RequestMapping("/system/sms/template/params")
@Tag(name = "系统短信模板参数")
public class SysSmsTemplateParamsController extends SecurityController {

    private final ISysSmsTemplateParamsService sysSmsTemplateParamsService;

    public SysSmsTemplateParamsController(ISysSmsTemplateParamsService sysSmsTemplateParamsService) {
        this.sysSmsTemplateParamsService = sysSmsTemplateParamsService;
    }

    /**
     * 查询系统短信模板参数列表
     *
     * @param templateId 模板记录ID
     * @param paramName  参数名称
     * @param paramType  参数类型
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @PreAuthorize("hasAuthority('sms:template:params:list')")
    @GetMapping("/list")
    @Operation(summary = "查询系统短信模板参数列表", parameters = {
            @Parameter(name = "templateId", description = "模板记录ID"),
            @Parameter(name = "paramName", description = "参数名称"),
            @Parameter(name = "paramType", description = "参数类型")
    })
    public TypedResult<TypedListData<SysSmsTemplateParams>> list(
            @RequestParam(value = "templateId") String templateId,
            @RequestParam(value = "paramName", required = false) String paramName,
            @RequestParam(value = "paramType", required = false) String paramType) {
        List<SysSmsTemplateParams> list = sysSmsTemplateParamsService.selectList(templateId, paramName, paramType);
        return TypedResult.list(list, list.size());
    }

    /**
     * 新增系统短信模板参数
     *
     * @param sysSmsTemplateParams 系统短信模板参数
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @Log(title = "系统短信模板参数", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('sms:template:params:add')")
    @PostMapping("/add")
    @Operation(summary = "新增系统短信模板参数")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysSmsTemplateParams sysSmsTemplateParams) {
        sysSmsTemplateParams.setCreatedBy(getUserId());
        sysSmsTemplateParams.setCreateByName(getName());
        boolean success = sysSmsTemplateParamsService.insert(sysSmsTemplateParams);
        return success
                ? TypedResult.success("新增系统短信模板参数成功", true)
                : TypedResult.error("新增系统短信模板参数失败", false);
    }

    /**
     * 保存编辑系统短信模板参数
     *
     * @param sysSmsTemplateParams 系统短信模板参数
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @Log(title = "系统短信模板参数", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('sms:template:params:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑系统短信模板参数")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysSmsTemplateParams sysSmsTemplateParams) {
        sysSmsTemplateParams.setUpdatedBy(getUserId());
        sysSmsTemplateParams.setUpdateByName(getName());
        boolean success = sysSmsTemplateParamsService.update(sysSmsTemplateParams);
        return success
                ? TypedResult.success("修改系统短信模板参数成功！", true)
                : TypedResult.error("修改系统短信模板参数失败", false);
    }

    /**
     * 删除系统短信模板参数
     *
     * @param ids 系统短信模板参数ID
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @Log(title = "系统短信模板参数", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('sms:template:params:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除系统短信模板参数", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysSmsTemplateParamsService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除系统短信模板参数成功", true)
                : TypedResult.error("删除系统短信模板参数失败", false);
    }
}
