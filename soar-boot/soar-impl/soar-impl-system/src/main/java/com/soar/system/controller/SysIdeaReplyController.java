package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.system.domain.SysIdeaReply;
import com.soar.system.service.ISysIdeaReplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 系统意见建议回复 Controller
 *
 * @author apple
 * @date 2023/07/23 16:55
 */
@RestController
@RequestMapping("/system/ideareply")
@Tag(name = "系统意见建议回复")
public class SysIdeaReplyController extends SecurityController {

    private final ISysIdeaReplyService sysIdeaReplyService;

    public SysIdeaReplyController(ISysIdeaReplyService sysIdeaReplyService) {
        this.sysIdeaReplyService = sysIdeaReplyService;
    }

    /**
     * 查询系统意见建议回复列表
     *
     * @param idea    意见ID
     * @param content 回复内容
     * @param replyTo 回复对象
     * @param praise  点赞数量
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 16:55
     */
    @PreAuthorize("hasAuthority('system:ideareply:list')")
    @GetMapping("/list")
    @Operation(summary = "查询系统意见建议回复列表", parameters = {
            @Parameter(name = "idea", description = "意见ID"),
            @Parameter(name = "content", description = "回复内容"),
            @Parameter(name = "replyTo", description = "回复对象"),
            @Parameter(name = "praise", description = "点赞数量")
    })
    public TypedResult<TypedListData<SysIdeaReply>> list(
            @RequestParam(value = "idea", required = false) Long idea,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "replyTo", required = false) String replyTo,
            @RequestParam(value = "praise", required = false) Long praise) {
        startPage();
        List<SysIdeaReply> list = sysIdeaReplyService.selectList(idea, content, replyTo, praise);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取系统意见建议回复详情
     *
     * @param id 系统意见建议回复ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:ideareply:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取系统意见建议回复详情", parameters = {
            @Parameter(name = "id", description = "系统意见建议回复ID")
    })
    public TypedResult<SysIdeaReply> byid(@RequestParam("id") Long id) {
        return TypedResult.success(sysIdeaReplyService.selectById(id));
    }

    /**
     * 新增系统意见建议回复
     *
     * @param sysIdeaReply 系统意见建议回复
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 16:55
     */
    @Log(title = "系统意见建议回复", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:ideareply:add')")
    @PostMapping("/add")
    @Operation(summary = "新增系统意见建议回复")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysIdeaReply sysIdeaReply) {
        sysIdeaReply.setCreatedBy(getUserId());
        sysIdeaReply.setCreatedAt(new Date());
        boolean success = sysIdeaReplyService.insert(sysIdeaReply);
        return success
                ? TypedResult.success("新增系统意见建议回复成功", true)
                : TypedResult.error("新增系统意见建议回复失败", false);
    }

    /**
     * 保存编辑系统意见建议回复
     *
     * @param sysIdeaReply 系统意见建议回复
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 16:55
     */
    @Log(title = "系统意见建议回复", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:ideareply:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑系统意见建议回复")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysIdeaReply sysIdeaReply) {
        sysIdeaReply.setUpdatedBy(getUserId());
        sysIdeaReply.setUpdatedAt(new Date());
        boolean success = sysIdeaReplyService.update(sysIdeaReply);
        return success
                ? TypedResult.success("修改系统意见建议回复成功！", true)
                : TypedResult.error("修改系统意见建议回复失败", false);
    }

    /**
     * 删除系统意见建议回复
     *
     * @param ids 系统意见建议回复ID
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 16:55
     */
    @Log(title = "系统意见建议回复", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:ideareply:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除系统意见建议回复", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(@RequestParam("ids") Long[] ids) {
        boolean success = sysIdeaReplyService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除系统意见建议回复成功", true)
                : TypedResult.error("删除系统意见建议回复失败", false);
    }
}
