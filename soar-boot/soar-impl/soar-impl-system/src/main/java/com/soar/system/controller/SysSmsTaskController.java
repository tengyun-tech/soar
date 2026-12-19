package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.system.domain.SysSmsTask;
import com.soar.system.service.ISysSmsTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 短信任务 Controller
 *
 * @author admin
 * @date 2024/09/10 11:35
 */
@RestController
@RequestMapping("/system/sms/task")
@Tag(name = "短信任务")
public class SysSmsTaskController extends SecurityController {

    private final ISysSmsTaskService sysSmsTaskService;

    public SysSmsTaskController(ISysSmsTaskService sysSmsTaskService) {
        this.sysSmsTaskService = sysSmsTaskService;
    }

    /**
     * 查询短信任务列表
     *
     * @param taskName 任务名称
     * @param status   任务状态
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @PreAuthorize("hasAuthority('sms:task:list')")
    @GetMapping("/list")
    @Operation(summary = "查询短信任务列表", parameters = {
            @Parameter(name = "taskName", description = "任务名称"),
            @Parameter(name = "status", description = "任务状态")
    })
    public TypedResult<TypedListData<SysSmsTask>> list(
            @RequestParam(value = "taskName", required = false) String taskName,
            @RequestParam(value = "status", required = false) String status) {
        startPage();
        List<SysSmsTask> list = sysSmsTaskService.selectList(taskName, status);
        list.forEach(SysSmsTask::maskSensitive);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取短信任务详情
     *
     * @param id 短信任务ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('sms:task:list')")
    @GetMapping("/detail")
    @Operation(summary = "获取短信任务详情", parameters = {
            @Parameter(name = "id", description = "短信任务ID")
    })
    public TypedResult<SysSmsTask> detail(@RequestParam("id") Long id) {
        SysSmsTask task = sysSmsTaskService.selectById(id);
        if (task != null) {
            task.maskSensitive();
        }
        return TypedResult.success(task);
    }

    /**
     * 新增短信任务
     *
     * @param sysSmsTask 短信任务
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @Log(title = "短信任务", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('sms:task:add')")
    @PostMapping("/add")
    @Operation(summary = "新增短信任务")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysSmsTask sysSmsTask) {
        sysSmsTask.setCreatedBy(getUserId());
        sysSmsTask.setCreateByName(getName());
        boolean success = sysSmsTaskService.insert(sysSmsTask);
        return success
                ? TypedResult.success("新增短信任务成功", true)
                : TypedResult.error("新增短信任务失败", false);
    }

    /**
     * 保存编辑短信任务
     *
     * @param sysSmsTask 短信任务
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @Log(title = "短信任务", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('sms:task:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑短信任务")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysSmsTask sysSmsTask) {
        sysSmsTask.setUpdatedBy(getUserId());
        sysSmsTask.setUpdateByName(getName());
        boolean success = sysSmsTaskService.update(sysSmsTask);
        return success
                ? TypedResult.success("修改短信任务成功！", true)
                : TypedResult.error("修改短信任务失败", false);
    }

    /**
     * 立即执行短信任务
     *
     * @param id 任务ID
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @Log(title = "短信任务", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('sms:task:exec')")
    @PostMapping("/exec")
    @Operation(summary = "执行短信任务", parameters = {
            @Parameter(name = "id", description = "任务ID", required = true)
    })
    public TypedResult<Boolean> taskExec(@RequestParam("id") Long id) {
        boolean success = sysSmsTaskService.execById(id);
        return success
                ? TypedResult.success("执行短信任务成功！", true)
                : TypedResult.error("执行短信任务失败", false);
    }

    /**
     * 删除短信任务
     *
     * @param ids 短信任务ID
     * @return 操作结果
     * @author admin
     * @date 2024/09/10 11:35
     */
    @Log(title = "短信任务", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('sms:task:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除短信任务", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysSmsTaskService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除短信任务成功", true)
                : TypedResult.error("删除短信任务失败", false);
    }
}
