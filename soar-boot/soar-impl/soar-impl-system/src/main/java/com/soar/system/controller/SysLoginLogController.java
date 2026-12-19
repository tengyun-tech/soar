package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.github.pagehelper.PageInfo;
import com.soar.core.annotation.Log;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.system.domain.SysLoginLog;
import com.soar.system.service.ISysLoginLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统访问记录
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/system/loginLog")
@Tag(name = "登录日志")
public class SysLoginLogController extends SecurityController {

    private final ISysLoginLogService loginLogService;

    public SysLoginLogController(ISysLoginLogService loginLogService) {
        this.loginLogService = loginLogService;
    }

    /**
     * 查看日志列表
     *
     * @param ipaddr
     * @param userName
     * @param status
     * @return
     */
    @PreAuthorize("hasAuthority('system:loginlog:list')")
    @GetMapping("/list")
    @Operation(summary = "查看日志列表", parameters = {
            @Parameter(name = "ipaddr", description = "ip地址"),
            @Parameter(name = "userName", description = "操作人"),
            @Parameter(name = "status", description = "状态")
    })
    public TypedResult<TypedListData<SysLoginLog>> list(
            String ipaddr,
            String userName,
            String status) {
        startPage();
        List<SysLoginLog> list = loginLogService.selectList(ipaddr, userName, status);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 删除登录日志
     *
     * @param ids 日志id
     * @return 结果
     */
    @PreAuthorize("hasAuthority('system:loginlog:remove')")
    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove")
    @Operation(summary = "删除登录日志", parameters = {
            @Parameter(name = "ids", description = "id列表")
    })
    public TypedResult<Integer> remove(@RequestParam("ids") Long[] ids) {
        return TypedResult.success(loginLogService.deleteByIds(ids));
    }

    /**
     * 清空登录日志
     *
     * @return 结果
     */
    @PreAuthorize("hasAuthority('system:loginlog:clean')")
    @Log(title = "登录日志", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clean")
    @Operation(summary = "清空登录日志")
    public TypedResult<Void> clean() {
        loginLogService.clean();
        return TypedResult.success((Void) null);
    }

    /**
     * 导出操作日志
     *
     * @param ipaddr
     * @param userName
     * @param status
     * @return
     */
    @Log(title = "登录日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("hasAuthority('system:loginlog:export')")
    @GetMapping("/export")
    @Operation(summary = "导出操作日志", parameters = {
            @Parameter(name = "ipaddr", description = "ip地址"),
            @Parameter(name = "userName", description = "操作人"),
            @Parameter(name = "status", description = "状态")
    })
    public TypedResult<Map<String, Object>> export(@RequestParam("ipaddr") String ipaddr,
                                                   @RequestParam("userName") String userName,
                                                   @RequestParam("status") String status) {
        startPage();
        List<SysLoginLog> list = loginLogService.selectList(ipaddr, userName, status);
        String fileName = ExcelUtils.exportExcelToFile(list, "登录日志", SysLoginLog.class);
        Map<String, Object> map = new HashMap<>(1);
        map.put("fileName", fileName);
        return TypedResult.success(map);
    }
}
