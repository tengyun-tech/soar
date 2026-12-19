package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.core.config.ServerConfig;
import com.soar.system.domain.SysIdea;
import com.soar.system.domain.SysIdeaReply;
import com.soar.system.service.ISysIdeaReplyService;
import com.soar.system.service.ISysIdeaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 系统意见建议 Controller
 *
 * @author apple
 * @date 2023/07/23 15:27
 */
@RestController
@RequestMapping("/system/idea")
@Tag(name = "系统意见建议")
@Slf4j
public class SysIdeaController extends SecurityController {

    private final ISysIdeaService sysIdeaService;
    private final ISysIdeaReplyService sysIdeaReplyService;

    private final ServerConfig serverConfig;

    public SysIdeaController(ISysIdeaService sysIdeaService, ISysIdeaReplyService sysIdeaReplyService, ServerConfig serverConfig) {
        this.sysIdeaService = sysIdeaService;
        this.sysIdeaReplyService = sysIdeaReplyService;
        this.serverConfig = serverConfig;
    }

    /**
     * 查询系统意见建议列表
     *
     * @param type    类型,1-功能建议,2-BUG反馈,3-业务咨询
     * @param content 内容
     * @param contact 联系方式
     * @param status  状态,0-未回复,1-已回复
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 15:27
     */
    @PreAuthorize("hasAuthority('system:idea:list')")
    @GetMapping("/list")
    @Operation(summary = "查询系统意见建议列表", parameters = {
            @Parameter(name = "type", description = "类型,1-功能建议,2-BUG反馈,3-业务咨询"),
            @Parameter(name = "content", description = "内容"),
            @Parameter(name = "contact", description = "联系方式"),
            @Parameter(name = "status", description = "状态,0-未回复,1-已回复")
    })
    public TypedResult<TypedListData<SysIdea>> list(
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "contact", required = false) String contact,
            @RequestParam(value = "status", required = false) Integer status) {
        startPage();
        List<SysIdea> list = sysIdeaService.selectList(type, content, contact, status, null);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 查询当前登录用户的意见建议
     *
     * @return 当前用户意见建议分页列表
     * @author apple
     * @date 2023/9/13 15:49
     */
    @PreAuthorize("hasAuthority('system:idea:list')")
    @GetMapping("/list/user")
    @Operation(summary = "查询当前登录用户的意见建议")
    public TypedResult<TypedListData<SysIdea>> listByUser() {
        startPage();
        List<SysIdea> list = sysIdeaService.selectList(null, null, null, null, getUserId());
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取系统意见建议详情
     *
     * @param id 系统意见建议ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:idea:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取系统意见建议详情", parameters = {
            @Parameter(name = "id", description = "系统意见建议ID")
    })
    public TypedResult<SysIdea> byid(@RequestParam("id") Long id) {
        return TypedResult.success(sysIdeaService.selectById(id));
    }

    /**
     * 新增系统意见建议
     *
     * @param sysIdea 系统意见建议
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 15:27
     */
    @Log(title = "系统意见建议", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:idea:add')")
    @PostMapping("/add")
    @Operation(summary = "新增系统意见建议")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysIdea sysIdea) {
        sysIdea.setStatus(0);
        sysIdea.setCreatedBy(getUserId());
        sysIdea.setCreatedAt(new Date());
        boolean success = sysIdeaService.insert(sysIdea);
        return success
                ? TypedResult.success("新增系统意见建议成功", true)
                : TypedResult.error("新增系统意见建议失败", false);
    }

    /**
     * 保存编辑系统意见建议
     *
     * @param sysIdea 系统意见建议
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 15:27
     */
    @Log(title = "系统意见建议", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:idea:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑系统意见建议")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysIdea sysIdea) {
        sysIdea.setUpdatedBy(getUserId());
        sysIdea.setUpdatedAt(new Date());
        boolean success = sysIdeaService.update(sysIdea);
        return success
                ? TypedResult.success("修改系统意见建议成功！", true)
                : TypedResult.error("修改系统意见建议失败", false);
    }

    /**
     * 删除系统意见建议
     *
     * @param uids 系统意见建议ID
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 15:27
     */
    @Log(title = "系统意见建议", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:idea:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除系统意见建议", parameters = {
            @Parameter(name = "uids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysIdeaService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除系统意见建议成功", true)
                : TypedResult.error("删除系统意见建议失败", false);
    }

    /**
     * 回复
     *
     * @param ideaId 建议ID
     * @param content
     * @param replyTo
     * @return 响应结果
     * @author yangzn
     * @date 2023/10/8 23:03
     */
    @Log(title = "系统意见建议 ", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:idea:add')")
    @PostMapping("reply")
    @Operation(summary = "回复", parameters = {
            @Parameter(name = "ideaId", description = "建议ID", required = true),
            @Parameter(name = "content", description = "内容", required = true),
            @Parameter(name = "replyTo", description = "回复对象")
    })
    public TypedResult<SysIdeaReply> reply(@RequestParam("ideaId") String ideaId,
                                           @RequestParam("content") String content,
                                           @RequestParam("replyTo") Long replyTo) {
        return TypedResult.success(sysIdeaService.reply(ideaId, content, getUserId(), replyTo));
    }

    /**
     * 获取回复记录
     *
     * @param ideaId 建议ID
     * @return 响应结果
     * @author apple
     * @date 2023/7/23 17:00
     */
    @PreAuthorize("hasAuthority('system:idea:list')")
    @GetMapping("replylist")
    @Operation(summary = "获取回复记录", parameters = {
            @Parameter(name = "ideaId", description = "建议ID", required = true)
    })
    public TypedResult<List<SysIdeaReply>> replyList(@RequestParam("ideaId") Long ideaId) {
        SysIdea sysIdea = sysIdeaService.selectById(ideaId);
        if (sysIdea == null) {
            return TypedResult.success(List.of());
        }
        return TypedResult.success(sysIdeaReplyService.selectByIdea(sysIdea.getId()));
    }
}
