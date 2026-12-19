package com.soar.system.controller;

import cn.hutool.core.bean.BeanUtil;
import com.soar.auth.controller.SecurityController;
import com.soar.auth.utils.SecurityUtil;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.core.config.ServerConfig;
import com.soar.common.enums.BusinessType;
import com.soar.socket.domain.MessageData;
import com.soar.socket.domain.MessageType;
import com.soar.socket.domain.WebSocketMessage;
import com.soar.system.domain.SysUser;
import com.soar.system.domain.SysUserSetting;
import com.soar.system.service.*;
import com.soar.system.utils.AvatarHelper;
import com.soar.system.vo.MenuVo;
import com.soar.web.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 个人信息 业务处理
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/system/user")
@Tag(name = "登录信息")
@RequiredArgsConstructor
@Slf4j
public class ProfileController extends SecurityController {
    private final ISysMenuService sysMenuService;
    private final ISysUserService sysUserService;
    private final ServerConfig serverConfig;
    private final ISysDiskFileService sysDiskFileService;
    private final ISysRoleService sysRoleService;
    private final ISysUserSettingService sysUserSettingService;
    private final PasswordService passwordService;
    private final MessageService messageService;


    /**
     * 获取当前用户登录信息，用户基本信息、权限、菜单
     *
     * @return 用户基本信息、权限、菜单
     */
    @GetMapping("/getLoginUserInfo")
    @Operation(summary = "获取当前用户登录信息，用户基本信息、权限、菜单")
    public TypedResult<Map<String, Object>> getLoginUserInfo() {
        Map<String, Object> map = new HashMap<>(3);
        SysUser user = getUser();
        if (user == null) {
            return TypedResult.error(ErrorCode.ERROR_USER_STATUS, ErrorCode.ERROR_USER_STATUS.getName(), null);
        }
        SysUser sysUser = new SysUser();
        BeanUtil.copyProperties(user, sysUser);
        Set<String> perms = sysMenuService.selectPermsByUser(user.getId(), user.isSuperAdmin());
        List<MenuVo> menus = sysMenuService.selectByUser(user.getId(), user.isSuperAdmin());
        Map<String, Object> roles = sysRoleService.selectMapByUserId(user.getId());
        roles.remove("roles");
        SysUserSetting us = sysUserSettingService.selectByUserId(user.getId());

        map.put("menu", menus);
        map.put("permission", perms);
        map.put("user", sysUser);
        map.put("roles", roles);
        map.put("setting", us);
        return TypedResult.success(map);
    }

    /**
     * 获取当前登录用户详细信息，用户基本信息、部门
     *
     * @return 用户基本信息、部门
     */
    @GetMapping("/getUserInfo")
    @Operation(summary = "获取当前用户详细信息，用户基本信息、部门")
    public TypedResult<SysUser> getUserInfo() {
        SysUser sysUser = sysUserService.selectById(getUserId());
        return TypedResult.success(sysUser);
    }

    /**
     * 更新用户头像
     *
     * @param userId     用户ID
     * @param avatarFile 文件
     * @return 修改结果
     */
    @Log(title = "更新用户头像", businessType = BusinessType.UPDATE)
    @PutMapping("/avatar")
    @Operation(summary = "更新用户头像")
    public TypedResult<SysUser> updateAvatar(@Validated(EditGroup.class) Long userId, String avatarFile) {
        //移动文件到头像保存目录
        AvatarHelper ah = createAvatarHelper(userId, avatarFile);
        try {
            ah.saveAvatar();
            //删除临时目录中的图片
            sysDiskFileService.deleteByFileName(avatarFile);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return TypedResult.error(e.getMessage(), null);
        }
        SysUser user = new SysUser();
        user.setId(userId);
        user.setAvatar(ah.getAvatarUrl());
        user.setUpdatedAt(new Date());
        user.setUpdatedBy(getUserId());
        if (sysUserService.update(user, false)) {
            SysUser sysUser = sysUserService.selectById(user.getId());
            setUser(sysUser, false);
            return TypedResult.success(sysUser);
        }
        return TypedResult.error("更新头像失败", null);
    }

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     * @return 修改结果
     */
    @Log(title = "更新用户信息", businessType = BusinessType.UPDATE)
    @PutMapping("/update")
    @Operation(summary = "更新用户信息")
    public TypedResult<SysUser> update(@Validated(EditGroup.class) SysUser user) {
        if (sysUserService.update(user, false)) {
            SysUser sysUser = sysUserService.selectById(user.getId());
            setUser(sysUser, true);
            return TypedResult.success(sysUser);
        }
        return TypedResult.error("更新用户信息失败", null);
    }

    /**
     * 修改密码
     *
     * @param newPassword 新密码
     * @param oldPassword 旧密码
     * @return 结果
     */
    @Log(title = "修改密码", businessType = BusinessType.UPDATE)
    @PutMapping("/modifyPassword")
    @Validated
    @Operation(summary = "修改密码", parameters = {
            @Parameter(name = "newPassword", description = "新密码"),
            @Parameter(name = "oldPassword", description = "旧密码")
    })
    public TypedResult<Void> modifyPassword(
            HttpServletRequest request,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("oldPassword") String oldPassword) {
        SysUser user = getUser();
        String appid = SecurityUtil.getAppid(request);
        if (sysUserService.modifyPassword(user, decryptPassword(appid, oldPassword), decryptPassword(appid, newPassword))) {
            setUser(sysUserService.selectById(user.getId()), true);
            return TypedResult.success("密码设置成功", null);
        }
        return TypedResult.error("密码设置失败", null);
    }

    /**
     * 发送消息给用户
     *
     * @return 空载荷发送结果
     * @author Tengyun Tech
     * @date 2025/6/18 21:48
     */
    @PostMapping("sendMsgToUser")
    @Operation(summary = "发送消息给用户", parameters = {
            @Parameter(name = "userId", description = "用户ID"),
            @Parameter(name = "message", description = "消息内容")
    })
    public TypedResult<Void> sendMsgToUser(Long userId, String message) {
        sendTipMessage(userId, message);
        return TypedResult.success(null);
    }

    protected AvatarHelper createAvatarHelper(Long userId, String avatarFile) {
        return new AvatarHelper(userId).setAvatarFile(avatarFile).setServerConfig(serverConfig);
    }

    protected String decryptPassword(String appid, String password) {
        return passwordService.decrypt(appid, password);
    }

    protected void sendTipMessage(Long userId, String message) {
        messageService.sendMsg(WebSocketMessage.build().addReceiver(String.valueOf(userId))
                .setData(MessageData.build().setType(MessageType.TIP).setMsg(message)));
    }
}
