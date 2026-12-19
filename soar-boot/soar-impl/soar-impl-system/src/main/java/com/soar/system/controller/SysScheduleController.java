package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.system.domain.SysSchedule;
import com.soar.system.service.ISysScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 待办事项 Controller
 *
 * @author admin
 * @date 2024/06/05 16:21
 */
@RestController
@RequestMapping("/system/schedule")
@Tag(name = "待办事项")
public class SysScheduleController extends SecurityController {

    private final ISysScheduleService scheduleService;

    public SysScheduleController(ISysScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    /**
     * 查询待办事项列表
     *
     * @param title    标题
     * @param state    完成状态
     * @param priority 优先级
     * @return 操作结果
     * @author admin
     * @date 2024/06/05 16:21
     */
    @PreAuthorize("hasAuthority('system:task:info:list')")
    @GetMapping("/list")
    @Operation(summary = "查询待办事项列表", parameters = {
            @Parameter(name = "title", description = "标题"),
            @Parameter(name = "state", description = "完成状态"),
            @Parameter(name = "priority", description = "优先级"),
    })
    public TypedResult<TypedListData<SysSchedule>> list(
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "state", required = false) String state,
            @RequestParam(value = "priority", required = false) String priority) {
        startPage();
        List<SysSchedule> list = scheduleService.selectList(title, state, priority, getUserId());
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取待办事项日历
     *
     * @param yearMonth 检索年月
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:task:info:list')")
    @GetMapping("/getCalendar")
    @Operation(summary = "获取待办事项日历", parameters = {
            @Parameter(name = "yearMonth", description = "检索年月")
    })
    public TypedResult<Map<LocalDate, List<Map<String, Object>>>> getCalendar(@RequestParam("yearMonth") String yearMonth) {
        return TypedResult.success(scheduleService.getCalender(getUserId(), yearMonth));
    }

    /**
     * 获取待办事项详情
     *
     * @param id 待办事项ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:task:info:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取待办事项详情", parameters = {
            @Parameter(name = "id", description = "待办事项ID")
    })
    public TypedResult<SysSchedule> byid(@RequestParam("id") Long id) {
        return TypedResult.success(scheduleService.selectById(id));
    }

    /**
     * 新增待办事项
     *
     * @param taskInfo 待办事项
     * @return 操作结果
     * @author admin
     * @date 2024/06/05 16:21
     */
    @Log(title = "待办事项", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:task:info:add')")
    @PostMapping("/add")
    @Operation(summary = "新增待办事项")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysSchedule taskInfo) {
        taskInfo.setCreatedBy(getUserId());
        taskInfo.setCreateByName(getName());
        taskInfo.setCreatedAt(new Date());
        boolean success = scheduleService.insert(taskInfo);
        return success
                ? TypedResult.success("新增成功", true)
                : TypedResult.error("新增失败", false);
    }

    /**
     * 保存编辑待办事项
     *
     * @param taskInfo 待办事项
     * @return 操作结果
     * @author admin
     * @date 2024/06/05 16:21
     */
    @Log(title = "待办事项", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:task:info:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑待办事项")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysSchedule taskInfo) {
        taskInfo.setUpdatedBy(getUserId());
        taskInfo.setUpdateByName(getName());
        taskInfo.setUpdatedAt(new Date());
        boolean success = scheduleService.update(taskInfo);
        return success
                ? TypedResult.success("修改成功！", true)
                : TypedResult.error("修改失败", false);
    }

    /**
     * 删除待办事项
     *
     * @param ids 待办事项ID
     * @return 操作结果
     * @author admin
     * @date 2024/06/05 16:21
     */
    @Log(title = "待办事项", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:task:info:edit')")
    @PutMapping("/finish")
    @Operation(summary = "完成待办事项", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> finish(
            @RequestParam("ids") Long[] ids) {
        boolean success = scheduleService.finishByIds(ids);
        return success
                ? TypedResult.success("请求成功", true)
                : TypedResult.error("请求失败", false);
    }

    /**
     * 删除待办事项
     *
     * @param ids 待办事项ID
     * @return 操作结果
     * @author admin
     * @date 2024/06/05 16:21
     */
    @Log(title = "待办事项", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:task:info:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除待办事项", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = scheduleService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除成功", true)
                : TypedResult.error("删除失败", false);
    }
}
