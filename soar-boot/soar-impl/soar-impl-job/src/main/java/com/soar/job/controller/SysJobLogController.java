package com.soar.job.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.annotation.Log;
import com.soar.core.utils.excel.ExcelUtils;
import com.github.pagehelper.PageInfo;
import com.soar.job.domain.SysJobLog;
import com.soar.job.service.SysJobLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 调度日志操作处理
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/monitor/jobLog")
public class SysJobLogController extends SecurityController {

    private final SysJobLogService jobLogService;

    public SysJobLogController(SysJobLogService jobLogService) {
        this.jobLogService = jobLogService;
    }

    /**
     * 任务日志列表
     *
     * @param jobLog 任务日志查询条件
     * @return 任务日志
     */
    @PreAuthorize("hasAuthority('monitor:job:list')")
    @GetMapping("/list")
    @Operation(summary = "任务日志列表")
    public TypedResult<TypedListData<SysJobLog>> list(SysJobLog jobLog) {
        startPage();
        List<SysJobLog> list = jobLogService.selectJobLogList(jobLog);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 删除任务日志
     *
     * @param ids 任务日志id数组
     * @return 删除结果
     */
    @Log(title = "调度日志", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('monitor:job:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除任务日志", parameters = {
            @Parameter(name = "ids", description = "id列表")
    })
    public TypedResult<Boolean> remove(@RequestParam("ids") Long[] ids) {
        return TypedResult.success(jobLogService.deleteJobLogByIds(ids));
    }

    /**
     * 清空任务日志
     *
     * @return 清空结果
     */
    @Log(title = "调度日志", businessType = BusinessType.CLEAN)
    @PreAuthorize("hasAuthority('monitor:job:remove')")
    @DeleteMapping("/clean")
    @Operation(summary = "清空任务日志")
    public TypedResult<Boolean> clean() {
        return TypedResult.success(jobLogService.cleanJobLog());
    }

    /**
     * 导出任务日志
     *
     * @param jobLog 导出查询条件
     * @return 任务日志导出结果
     */
    @Log(title = "调度日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("hasAuthority('monitor:job:export')")
    @GetMapping("/export")
    @Operation(summary = "导出任务日志")
    public TypedResult<Map<String, Object>> export(SysJobLog jobLog) {
        startPage();
        List<SysJobLog> list = jobLogService.selectJobLogList(jobLog);
        String fileName = exportJobLogList(list);
        Map<String, Object> map = new HashMap<>(1);
        map.put("fileName", fileName);
        return TypedResult.success(map);
    }

    protected String exportJobLogList(List<SysJobLog> list) {
        return ExcelUtils.exportExcelToFile(list, "调度日志", SysJobLog.class);
    }
}
