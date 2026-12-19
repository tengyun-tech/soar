package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.system.domain.SysSmsTemplate;
import com.soar.system.service.ISysSmsTemplateService;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统短信模板 Controller
 *
 * @author houzx
 * @date 2024/09/10 11:35
 */
@RestController
@RequestMapping("/system/sms/template")
@Tag(name = "系统短信模板")
public class SysSmsTemplateController extends SecurityController {

    private final ISysSmsTemplateService sysSmsTemplateService;

    public SysSmsTemplateController(ISysSmsTemplateService sysSmsTemplateService) {
        this.sysSmsTemplateService = sysSmsTemplateService;
    }

    /**
     * 查询全部系统短信模板列表
     *
     * @param templateName 短信模板名称
     * @param templateSn   短信模板编号
     * @param status       模板状态
     * @return 操作结果
     * @author houzx
     * @date 2024/09/10 11:35
     */
    @PreAuthorize("hasAuthority('sms:template:list')")
    @GetMapping("/listall")
    @Operation(summary = "查询系统短信模板列表", parameters = {
            @Parameter(name = "templateName", description = "短信模板名称"),
            @Parameter(name = "templateSn", description = "短信模板编号"),
            @Parameter(name = "status", description = "模板状态")
    })
    public TypedResult<List<SysSmsTemplate>> listAll(
            @RequestParam(value = "templateName", required = false) String templateName,
            @RequestParam(value = "templateSn", required = false) String templateSn,
            @RequestParam(value = "status", required = false) String status) {
        return TypedResult.success(sysSmsTemplateService.selectList(templateName, templateSn, status));
    }

    /**
     * 查询系统短信模板列表
     *
     * @param templateName 短信模板名称
     * @param templateSn   短信模板编号
     * @param status       模板状态
     * @return 操作结果
     * @author houzx
     * @date 2024/09/10 11:35
     */
    @PreAuthorize("hasAuthority('sms:template:list')")
    @GetMapping("/list")
    @Operation(summary = "查询系统短信模板列表", parameters = {
            @Parameter(name = "templateName", description = "短信模板名称"),
            @Parameter(name = "templateSn", description = "短信模板编号"),
            @Parameter(name = "status", description = "模板状态")
    })
    public TypedResult<TypedListData<SysSmsTemplate>> list(
            @RequestParam(value = "templateName", required = false) String templateName,
            @RequestParam(value = "templateSn", required = false) String templateSn,
            @RequestParam(value = "status", required = false) String status) {
        startPage();
        List<SysSmsTemplate> templates = sysSmsTemplateService.selectList(templateName, templateSn, status);
        return TypedResult.list(templates, new PageInfo<>(templates).getTotal());
    }


    /**
     * 获取短信模板详情
     *
     * @param templateId 短信模板ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('sms:template:list')")
    @GetMapping("/detail")
    @Operation(summary = "获取短信模板详情", parameters = {
            @Parameter(name = "templateId", description = "短信模板ID")
    })
    public TypedResult<SysSmsTemplate> detail(@RequestParam("templateId") String templateId) {
        return TypedResult.success(sysSmsTemplateService.selectByTemplateId(templateId));
    }

    /**
     * 新增系统短信模板
     *
     * @param sysSmsTemplate 系统短信模板
     * @return 操作结果
     * @author houzx
     * @date 2024/09/10 11:35
     */
    @Log(title = "系统短信模板", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('sms:template:add')")
    @PostMapping("/add")
    @Operation(summary = "新增系统短信模板")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysSmsTemplate sysSmsTemplate) {
        sysSmsTemplate.setCreatedBy(getUserId());
        sysSmsTemplate.setCreateByName(getName());
        return sysSmsTemplateService.insert(sysSmsTemplate)
                ? TypedResult.success("新增系统短信模板成功", true)
                : TypedResult.error("新增系统短信模板失败", false);
    }

    /**
     * 保存编辑系统短信模板
     *
     * @param sysSmsTemplate 系统短信模板
     * @return 操作结果
     * @author houzx
     * @date 2024/09/10 11:35
     */
    @Log(title = "系统短信模板", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('sms:template:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑系统短信模板")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysSmsTemplate sysSmsTemplate) {
        sysSmsTemplate.setUpdatedBy(getUserId());
        sysSmsTemplate.setUpdateByName(getName());
        return sysSmsTemplateService.update(sysSmsTemplate)
                ? TypedResult.success("修改系统短信模板成功！", true)
                : TypedResult.error("修改系统短信模板失败", false);
    }

    /**
     * 删除系统短信模板
     *
     * @param ids 系统短信模板ID
     * @return 操作结果
     * @author houzx
     * @date 2024/09/10 11:35
     */
    @Log(title = "系统短信模板", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('sms:template:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除系统短信模板", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        return sysSmsTemplateService.deleteByIds(ids)
                ? TypedResult.success("删除系统短信模板成功", true)
                : TypedResult.error("删除系统短信模板失败", false);
    }
}
