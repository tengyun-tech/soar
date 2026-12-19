package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.system.domain.SysMsg;
import com.soar.system.domain.SysUser;
import com.soar.system.service.ISysMsgService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 系统消息 Controller
 *
 * @author admin
 * @date 2024/08/01 11:57
 */
@RestController
@RequestMapping("/system/msg")
@Tag(name = "系统消息")
public class SysMsgController extends SecurityController {

    private final ISysMsgService sysMsgService;

    public SysMsgController(ISysMsgService sysMsgService) {
        this.sysMsgService = sysMsgService;
    }

    /**
     * 查询系统消息列表
     *
     * @param msgId    消息ID
     * @param groupId  消息分组
     * @param type     消息类型
     * @param sender   发送人
     * @param receiver 接收人
     * @param content  内容
     * @param readed   已读标志
     * @return 操作结果
     * @author admin
     * @date 2024/08/01 11:57
     */
    @PreAuthorize("hasAuthority('system:msg:list')")
    @GetMapping("/list")
    @Operation(summary = "查询系统消息列表", parameters = {
            @Parameter(name = "msgId", description = "消息ID"),
            @Parameter(name = "groupId", description = "消息分组"),
            @Parameter(name = "type", description = "消息类型"),
            @Parameter(name = "sender", description = "发送人"),
            @Parameter(name = "receiver", description = "接收人"),
            @Parameter(name = "content", description = "内容"),
            @Parameter(name = "readed", description = "已读标志")
    })
    public TypedResult<TypedListData<SysMsg>> list(
            @RequestParam(value = "msgId", required = false) String msgId,
            @RequestParam(value = "groupId", required = false) Long groupId,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "sender", required = false) Long sender,
            @RequestParam(value = "receiver", required = false) Long receiver,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "readed", required = false) Long readed) {
        startPage();
        SysUser user = getUser();
        if (!user.isSuperAdmin()) {
            //非管理员账号，只能查自己的消息
            List<SysMsg> list = sysMsgService.userMsgList(msgId, groupId, type, getUserId(), content, readed);
            return TypedResult.list(list, new PageInfo<>(list).getTotal());
        }
        List<SysMsg> list = sysMsgService.selectList(msgId, groupId, type, sender, receiver, content, readed);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    //@PreAuthorize("hasAuthority('system:msg:list')")
    @GetMapping("/unread")
    @Operation(summary = "查询系统消息列表")
    public TypedResult<TypedListData<SysMsg>> getUnreadMsg() {
        List<SysMsg> list = sysMsgService.userMsgList(null, null, null, getUserId(), null, 0L);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取系统消息详情
     *
     * @param id 系统消息ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:msg:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取系统消息详情", parameters = {
            @Parameter(name = "id", description = "系统消息ID")
    })
    public TypedResult<SysMsg> byid(@RequestParam("id") Long id) {
        return TypedResult.success(sysMsgService.selectById(id));
    }

    /**
     * 发送系统消息
     *
     * @param receiver 系统消息
     * @param content  消息
     * @return 操作结果
     * @author admin
     * @date 2024/08/01 11:57
     */
    @Log(title = "系统消息", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:msg:add')")
    @PostMapping("/send")
    @Operation(summary = "新增系统消息")
    public TypedResult<Boolean> send(Long[] receiver, String content) {
        return sysMsgService.sendSystemMsg(receiver, content)
                ? TypedResult.success("发送系统消息成功", true)
                : TypedResult.error("发送系统消息失败", false);
    }

    /**
     * 保存编辑系统消息
     *
     * @param sysMsg 系统消息
     * @return 操作结果
     * @author admin
     * @date 2024/08/01 11:57
     */
    @Log(title = "系统消息", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:msg:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑系统消息")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysMsg sysMsg) {
        sysMsg.setUpdatedBy(getUserId());
        sysMsg.setUpdatedAt(new Date());
        return sysMsgService.update(sysMsg)
                ? TypedResult.success("修改系统消息成功！", true)
                : TypedResult.error("修改系统消息失败", false);
    }

    /**
     * 删除系统消息
     *
     * @param ids 系统消息ID
     * @return 操作结果
     * @author admin
     * @date 2024/08/01 11:57
     */
    @Log(title = "系统消息", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:msg:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除系统消息", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        return sysMsgService.deleteByIds(ids)
                ? TypedResult.success("删除系统消息成功", true)
                : TypedResult.error("删除系统消息失败", false);
    }

    @PreAuthorize("hasAuthority('system:msg:edit')")
    @PostMapping("/read")
    @Operation(summary = "阅读消息")
    public TypedResult<Void> read(Long id) {
        if (id == null) {
            return TypedResult.error("msgId不能为空", null);
        }
        SysMsg msg = new SysMsg();
        msg.setId(id);
        msg.incReaded();
        msg.setUpdatedAt(new Date());
        msg.setUpdatedBy(getUserId());
        sysMsgService.update(msg);
        return TypedResult.success(null);
    }

    @PreAuthorize("hasAuthority('system:msg:edit')")
    @PostMapping("/readall")
    @Operation(summary = "阅读全部消息")
    public TypedResult<Void> readAll() {
        sysMsgService.readAll(getUserId());
        return TypedResult.success(null);
    }


}
