package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.system.domain.SysSmsRecords;
import com.soar.system.service.ISysSmsRecordsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统短信记录 Controller
 *
 * @author admin
 * @date 2024/09/10 11:35
 */
@RestController
@RequestMapping("/system/sms/records")
@Tag(name = "系统短信记录")
public class SysSmsRecordsController extends SecurityController {

    private final ISysSmsRecordsService sysSmsRecordsService;

    public SysSmsRecordsController(ISysSmsRecordsService sysSmsRecordsService) {
        this.sysSmsRecordsService = sysSmsRecordsService;
    }

    /**
     * 查询系统短信记录列表
     *
     * @param templateId     模板记录ID
     * @param recipientPhone 接收手机号
     * @param status         状态
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @PreAuthorize("hasAuthority('sms:records:list')")
    @GetMapping("/list")
    @Operation(summary = "查询系统短信记录列表", parameters = {
            @Parameter(name = "templateId", description = "模板记录ID"),
            @Parameter(name = "recipientPhone", description = "接收手机号"),
            @Parameter(name = "status", description = "状态")
    })
    public TypedResult<TypedListData<SysSmsRecords>> list(
            @RequestParam(value = "templateId", required = false) String templateId,
            @RequestParam(value = "recipientPhone", required = false) String recipientPhone,
            @RequestParam(value = "status", required = false) String status) {
        startPage();
        List<SysSmsRecords> list = sysSmsRecordsService.selectList(templateId, recipientPhone, status);
        list.forEach(SysSmsRecords::maskSensitive);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取系统短信记录详情
     *
     * @param id 系统短信记录ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('sms:records:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取系统短信记录详情", parameters = {
            @Parameter(name = "id", description = "系统短信记录ID")
    })
    public TypedResult<SysSmsRecords> byid(@RequestParam("id") Long id) {
        SysSmsRecords record = sysSmsRecordsService.selectById(id);
        if (record != null) {
            record.maskSensitive();
        }
        return TypedResult.success(record);
    }

    /**
     * 新增系统短信记录
     *
     * @param sysSmsRecords 系统短信记录
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @Log(title = "系统短信记录", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('sms:records:add')")
    @PostMapping("/add")
    @Operation(summary = "新增系统短信记录")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysSmsRecords sysSmsRecords) {
        sysSmsRecords.setCreatedBy(getUserId());
        sysSmsRecords.setCreateByName(getName());
        boolean success = sysSmsRecordsService.insert(sysSmsRecords);
        return success
                ? TypedResult.success("新增系统短信记录成功", true)
                : TypedResult.error("新增系统短信记录失败", false);
    }

    /**
     * 保存编辑系统短信记录
     *
     * @param sysSmsRecords 系统短信记录
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @Log(title = "系统短信记录", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('sms:records:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑系统短信记录")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysSmsRecords sysSmsRecords) {
        sysSmsRecords.setUpdatedBy(getUserId());
        sysSmsRecords.setUpdateByName(getName());
        boolean success = sysSmsRecordsService.update(sysSmsRecords);
        return success
                ? TypedResult.success("修改系统短信记录成功！", true)
                : TypedResult.error("修改系统短信记录失败", false);
    }

    /**
     * 删除系统短信记录
     *
     * @param ids 系统短信记录ID
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @Log(title = "系统短信记录", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('sms:records:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除系统短信记录", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysSmsRecordsService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除系统短信记录成功", true)
                : TypedResult.error("删除系统短信记录失败", false);
    }
}
