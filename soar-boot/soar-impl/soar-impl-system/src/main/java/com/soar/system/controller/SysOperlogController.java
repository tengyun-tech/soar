package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.annotation.Log;
import com.soar.core.page.PageInfo;
import com.soar.core.page.PapeHelper;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.system.domain.SysOperLog;
import com.soar.system.service.ExportService;
import com.soar.system.service.ISysOperLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 操作日志记录
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/system/logs")
@Tag(name = "操作日志")
@RequiredArgsConstructor
public class SysOperlogController extends SecurityController {

    private final ISysOperLogService operLogService;
    private final ExportService exportService;

    /**
     * 系统操作日志列表
     *
     * @param operLog 操作日志查询条件
     * @return 日志列表
     */
    @PreAuthorize("hasAuthority('system:logs:list')")
    @GetMapping("/list")
    @Operation(summary = "系统操作日志列表")
    public TypedResult<TypedListData<SysOperLog>> list(SysOperLog operLog) {
        startPage();
        List<SysOperLog> list = operLogService.selectList(operLog);
        return TypedResult.list(list, new com.github.pagehelper.PageInfo<>(list).getTotal());
    }

    /**
     * 删除操作日志
     *
     * @param ids 日志id数组
     * @return 删除结果
     */
    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:logs:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除操作日志", parameters = {
            @Parameter(name = "ids", description = "id列表")
    })
    public TypedResult<Integer> remove(@RequestParam("ids") Integer[] ids) {
        return TypedResult.success(operLogService.deleteByIds(ids));
    }

    /**
     * 清空操作日志
     *
     * @return 清空结果
     */
    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @PreAuthorize("hasAuthority('system:logs:clean')")
    @DeleteMapping("/clean")
    @Operation(summary = "清空操作日志")
    public TypedResult<Void> clean() {
        operLogService.clean();
        return TypedResult.success((Void) null);
    }

    /**
     * 异步导出操作日志
     *
     * @param operLog 日志查询条件
     * @return 导出结果
     */
    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("hasAuthority('system:logs:export')")
    @GetMapping("/export")
    @Operation(summary = "导出操作日志")
    public TypedResult<Map<String, Object>> exportAsync(SysOperLog operLog) {
        PageInfo pageInfo = PapeHelper.buildPageRequest();
        String workId = exportService.run(getUserId(), () -> {
            startPage(pageInfo);
            List<SysOperLog> logList = operLogService.selectList(operLog);
            return ExcelUtils.exportExcelToFile(logList, "操作日志", SysOperLog.class);
        });
        Map<String, Object> data = new HashMap<>(2);
        data.put("fileName", "working");
        data.put("workId", workId);
        return TypedResult.success(ErrorCode.SUCCESS.getName(), data);
    }
}
