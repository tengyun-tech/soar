package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.system.domain.SysNotice;
import com.soar.system.domain.SysNoticeFile;
import com.soar.system.service.ISysNoticeFileService;
import com.soar.system.service.ISysNoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 通知公告 Controller
 *
 * @author apple
 * @date 2023/05/26 22:12
 */
@RestController
@RequestMapping("/system/notice")
@Tag(name = "通知公告")
public class SysNoticeController extends SecurityController {

    private final ISysNoticeService sysNoticeService;

    private final ISysNoticeFileService sysNoticeFileService;

    public SysNoticeController(ISysNoticeService sysNoticeService, ISysNoticeFileService sysNoticeFileService) {
        this.sysNoticeService = sysNoticeService;
        this.sysNoticeFileService = sysNoticeFileService;
    }

    /**
     * 查询通知公告列表
     *
     * @param types       类型
     * @param title       标题
     * @param description 内容
     * @return 操作结果
     * @author apple
     * @date 2023/05/26 22:12
     */
    //@PreAuthorize("hasAuthority('system:notice:list')")
    @PostMapping("/list")
    @Operation(summary = "查询通知公告列表", parameters = {
            @Parameter(name = "type", description = "类型"),
            @Parameter(name = "title", description = "标题"),
            @Parameter(name = "description", description = "简介")
    })
    public TypedResult<TypedListData<SysNotice>> list(
            String types,
            String title,
            String description) {
        startPage();
        List<SysNotice> list = sysNoticeService.selectList(types, title, description);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 查询用户的通知公告信息
     *
     * @param types       类型
     * @param title       标题
     * @param description 简介
     * @return 当前用户通知公告分页列表
     * @author apple
     * @date 2023/5/27 17:02
     */
    @PreAuthorize("hasAuthority('system:notice:list')")
    @PostMapping("/mylist")
    @Operation(summary = "查询用户的通知公告信息", parameters = {
            @Parameter(name = "type", description = "类型"),
            @Parameter(name = "title", description = "标题"),
            @Parameter(name = "description", description = "简介")
    })
    public TypedResult<TypedListData<SysNotice>> mylist(
            String types,
            String title,
            String description) {
        startPage();
        List<SysNotice> list = sysNoticeService.selectListByUser(getUserId(), types, title, description);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 未读的消息总数
     *
     * @param types 类型
     * @return 响应结果
     * @author apple
     * @date 2023/7/5 22:23
     */
    @PreAuthorize("hasAuthority('system:notice:list')")
    @PostMapping("/unreadForUser")
    @Operation(summary = "未读的消息总数", parameters = {
            @Parameter(name = "types", description = "类型")
    })
    public TypedResult<List<Map<String, Integer>>> unreadForUser(@RequestParam("types") String types) {
        List<Map<String, Integer>> ret = sysNoticeService.unreadForUser(getUserId(), types);
        return TypedResult.success(ret);
    }

    /**
     * 新增通知公告
     *
     * @param sysNotice 通知公告
     * @return 操作结果
     * @author apple
     * @date 2023/05/26 22:12
     */
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:notice:add')")
    @PostMapping("/add")
    @Operation(summary = "新增通知公告")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysNotice sysNotice) {
        sysNotice.setCreatedBy(getUserId());
        sysNotice.setCreatedAt(new Date());
        boolean success = sysNoticeService.insert(sysNotice);
        return success
                ? TypedResult.success("新增通知公告成功", true)
                : TypedResult.error("新增通知公告失败", false);
    }
    /**
     * 保存编辑通知公告
     *
     * @param sysNotice 通知公告
     * @return 操作结果
     * @author apple
     * @date 2023/05/26 22:12
     */
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:notice:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑通知公告")
    public TypedResult<Boolean> editSave(@RequestBody @Validated(EditGroup.class) SysNotice sysNotice) {
        sysNotice.setUpdatedBy(getUserId());
        sysNotice.setUpdatedAt(new Date());
        boolean success = sysNoticeService.update(sysNotice);
        return success
                ? TypedResult.success("修改通知公告成功！", true)
                : TypedResult.error("修改通知公告失败", false);
    }

    /**
     * 删除通知公告
     *
     * @param uids 通知公告ID
     * @return 操作结果
     * @author apple
     * @date 2023/05/26 22:12
     */
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:notice:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除通知公告", parameters = {
            @Parameter(name = "uids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysNoticeService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除通知公告成功", true)
                : TypedResult.error("删除通知公告失败", false);
    }

    /**
     * 查询系统消息文件列表
     *
     * @param noticeId 通知id
     * @return 操作结果
     * @author apple
     * @date 2023/05/26 22:26
     */
    @PreAuthorize("hasAuthority('system:notice:list')")
    @GetMapping("/files")
    @Operation(summary = "查询系统消息文件列表", parameters = {
            @Parameter(name = "noticeId", description = "通知ID")
    })
    public TypedResult<TypedListData<SysNoticeFile>> files(
            @RequestParam("noticeId") Long noticeId) {
        SysNotice sysNotice = sysNoticeService.selectById(noticeId);
        if (sysNotice == null) {
            return TypedResult.list(List.of(), 0);
        }
        startPage();
        List<SysNoticeFile> list = sysNoticeFileService.selectList(sysNotice.getId(), null);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 阅读通知公告
     *
     * @param id 通知公告ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 17:21
     */
    @PreAuthorize("hasAuthority('system:notice:list')")
    @PostMapping("/read")
    @Operation(summary = "阅读通知公告", parameters = {
            @Parameter(name = "id", description = "通知公告ID")
    })
    public TypedResult<SysNotice> readNotice(
            @RequestParam("id") Long id) {
        SysNotice sysNotice = sysNoticeService.readNotice(getUserId(), String.valueOf(id));
        return TypedResult.success(sysNotice);
    }

    /**
     * 获取通知公告详情
     *
     * @param id 通知公告ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:notice:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取通知公告详情", parameters = {
            @Parameter(name = "id", description = "通知公告ID")
    })
    public TypedResult<SysNotice> byid(@RequestParam("id") Long id) {
        return TypedResult.success(sysNoticeService.selectById(id));
    }
}
