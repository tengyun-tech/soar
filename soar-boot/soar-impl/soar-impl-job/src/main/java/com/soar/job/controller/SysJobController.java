package com.soar.job.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.core.exception.job.TaskException;
import com.soar.core.utils.excel.ExcelUtils;
import com.github.pagehelper.PageInfo;
import com.soar.job.domain.SysJob;
import com.soar.job.service.SysJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.quartz.SchedulerException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 调度任务信息操作处理
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/monitor/job")
public class SysJobController extends SecurityController {

    private final SysJobService jobService;

    public SysJobController(SysJobService jobService) {
        this.jobService = jobService;
    }

    /**
     * 获取任务列表
     *
     * @param job 查询条件
     * @return 列表数据
     */
    @PreAuthorize("hasAuthority('monitor:job:list')")
    @GetMapping("/list")
    @Operation(summary = "获取任务列表")
    public TypedResult<TypedListData<SysJob>> list(SysJob job) {
        startPage();
        List<SysJob> list = jobService.selectJobList(job);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 删除任务
     *
     * @param ids 任务id数组
     * @return 删除结果
     * @throws SchedulerException 任务调度异常
     */
    @Log(title = "定时任务", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('monitor:job:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除任务", parameters = {
            @Parameter(name = "ids", description = "id列表")
    })
    public TypedResult<Boolean> remove(@RequestParam("ids") Long[] ids) throws SchedulerException {
        return TypedResult.success(jobService.deleteJobByIds(ids));
    }

    /**
     * 任务调度状态修改
     *
     * @param job 任务信息
     * @return 更新结果
     * @throws SchedulerException 任务调度异常
     */
    @Log(title = "定时任务", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('monitor:job:changeStatus')")
    @PutMapping("/changeStatus")
    @Operation(summary = "任务调度状态修改")
    public TypedResult<Boolean> changeStatus(SysJob job) throws SchedulerException {
        SysJob newJob = jobService.selectJobById(job.getId());
        newJob.setStatus(job.getStatus());
        return TypedResult.success(jobService.changeStatus(newJob));
    }

    /**
     * 任务调度立即执行一次
     *
     * @param job 任务信息
     * @return 执行结果
     * @throws SchedulerException 任务调度异常
     */
    @Log(title = "定时任务", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('monitor:job:changeStatus')")
    @PostMapping("/run")
    @Operation(summary = "任务调度立即执行一次")
    public TypedResult<Boolean> run(SysJob job) throws SchedulerException {
        boolean result = jobService.run(job);
        return result
                ? TypedResult.success("执行成功", true)
                : TypedResult.error("执行失败", false);
    }

    /**
     * 新增保存调度
     *
     * @param job 任务信息
     * @return 增加结果
     * @throws SchedulerException 任务调度异常
     * @throws TaskException      任务执行异常
     */
    @Log(title = "定时任务", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('monitor:job:add')")
    @PostMapping("/add")
    @Operation(summary = "新增保存调度")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysJob job) throws SchedulerException, TaskException {
        job.setCreatedBy(this.getUserId());
        return TypedResult.success(jobService.insertJob(job));
    }

    /**
     * 修改保存调度
     *
     * @param job 任务信息
     * @return 修改结果
     * @throws SchedulerException 任务调度异常
     * @throws TaskException      任务执行异常
     */
    @Log(title = "定时任务", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('monitor:job:edit')")
    @PutMapping("/edit")
    @Operation(summary = "修改保存调度")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysJob job) throws SchedulerException, TaskException {
        job.setUpdatedBy(this.getUserId());
        return TypedResult.success(jobService.updateJob(job));
    }

    /**
     * 校验cron表达式是否有效
     *
     * @param job 包含cron的任务信息
     * @return 校验结果
     */
    @GetMapping("/checkCronExpressionIsValid")
    @Operation(summary = "校验cron表达式是否有效")
    public TypedResult<Boolean> checkCronExpressionIsValid(SysJob job) {
        return TypedResult.success(jobService.checkCronExpressionIsValid(job.getCronExpression()));
    }

    /**
     * 导出定时任务信息
     *
     * @param job 定时任务查询条件
     * @return 导出文件结果
     */
    @Log(title = "定时任务", businessType = BusinessType.EXPORT)
    @PreAuthorize("hasAuthority('monitor:job:export')")
    @GetMapping("/export")
    @Operation(summary = "导出定时任务信息")
    public TypedResult<Map<String, Object>> export(SysJob job) {
        startPage();
        List<SysJob> list = jobService.selectJobList(job);
        String fileName = exportJobList(list);
        Map<String, Object> map = new HashMap<>(1);
        map.put("fileName", fileName);
        return TypedResult.success(map);
    }

    protected String exportJobList(List<SysJob> list) {
        return ExcelUtils.exportExcelToFile(list, "定时任务", SysJob.class);
    }
}
