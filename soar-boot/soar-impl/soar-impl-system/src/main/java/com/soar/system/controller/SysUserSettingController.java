package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.util.StringUtils;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.core.utils.file.OssUtils;
import com.soar.system.domain.SysUserSetting;
import com.soar.system.service.ISysUserSettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * 用户设置 Controller
 *
 * @author Tengyun Tech
 * @date 2024/02/06 20:57
 */
@RestController
@RequestMapping("/system/usersetting")
@Tag(name = "用户设置")
@Slf4j
public class SysUserSettingController extends SecurityController {

    private final ISysUserSettingService sysUserSettingService;

    public SysUserSettingController(ISysUserSettingService sysUserSettingService) {
        this.sysUserSettingService = sysUserSettingService;
    }

    /**
     * 查询用户设置列表
     *
     * @param userId  用户
     * @param favMenu 收藏的菜单
     * @param skin    系统皮肤
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2024/02/06 20:57
     */
    @GetMapping("/list")
    @Operation(summary = "查询用户设置列表", parameters = {
            @Parameter(name = "userId", description = "用户"),
            @Parameter(name = "favMenu", description = "收藏的菜单"),
            @Parameter(name = "skin", description = "系统皮肤")
    })
    public TypedResult<TypedListData<SysUserSetting>> list(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "favMenu", required = false) String favMenu,
            @RequestParam(value = "skin", required = false) String skin) {
        startPage();
        List<SysUserSetting> list = sysUserSettingService.selectList(userId, favMenu, skin);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取用户设置详情
     *
     * @param id 用户设置ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @GetMapping("/byid")
    @Operation(summary = "获取用户设置详情", parameters = {
            @Parameter(name = "id", description = "用户设置ID")
    })
    public TypedResult<SysUserSetting> byid(@RequestParam("id") Long id) {
        return TypedResult.success(sysUserSettingService.selectById(id));
    }

    /**
     * 保存用户设置
     *
     * @param sysUserSetting 用户设置
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/2/6 22:10
     */
    @Log(title = "用户设置", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    @Operation(summary = "保存用户设置")
    public TypedResult<Boolean> save(@Validated(AddGroup.class) SysUserSetting sysUserSetting) {
        boolean success = sysUserSettingService.save(sysUserSetting);
        return success
                ? TypedResult.success("保存用户设置成功", true)
                : TypedResult.error("保存用户设置失败", false);
    }

    /**
     * 新增用户设置
     *
     * @param sysUserSetting 用户设置
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2024/02/06 20:57
     */
    @Log(title = "用户设置", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @Operation(summary = "新增用户设置")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysUserSetting sysUserSetting) {
        sysUserSetting.setCreatedBy(getUserId());
        sysUserSetting.setCreatedAt(new Date());
        boolean success = sysUserSettingService.insert(sysUserSetting);
        return success
                ? TypedResult.success("新增用户设置成功", true)
                : TypedResult.error("新增用户设置失败", false);
    }

    /**
     * 保存编辑用户设置
     *
     * @param sysUserSetting 用户设置
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2024/02/06 20:57
     */
    @Log(title = "用户设置", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    @Operation(summary = "保存编辑用户设置")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysUserSetting sysUserSetting) {
        sysUserSetting.setUpdatedBy(getUserId());
        sysUserSetting.setUpdatedAt(new Date());
        boolean success = sysUserSettingService.update(sysUserSetting);
        return success
                ? TypedResult.success("修改用户设置成功！", true)
                : TypedResult.error("修改用户设置失败", false);
    }

    /**
     * 删除用户设置
     *
     * @param ids 用户设置ID
     * @return 操作结果
     * @author Tengyun Tech
     * @date 2024/02/06 20:57
     */
    @Log(title = "用户设置", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove")
    @Operation(summary = "删除用户设置", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysUserSettingService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除用户设置成功", true)
                : TypedResult.error("删除用户设置失败", false);
    }

    /**
     * 保存用户自定义样式
     *
     * @param theme 样式
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/2/7 14:36
     */
    @Log(title = "用户设置", businessType = BusinessType.INSERT)
    @PostMapping("/theme")
    @Operation(summary = "保存用户自定义样式", parameters = {
            @Parameter(name = "theme", description = "样式内容")
    })
    public TypedResult<Void> themeSave(@RequestParam String theme) {
        try {
            sysUserSettingService.saveTheme(getUserId(), theme);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return TypedResult.success(null);
    }

    /**
     * 获取用户自定义样式
     *
     * @author Tengyun Tech
     * @date 2024/2/7 14:36
     */
    @Log(title = "用户设置", businessType = BusinessType.DELETE)
    @GetMapping("/theme")
    @Operation(summary = "获取用户自定义样式")
    public void themeView(HttpServletResponse response) throws IOException {
        Long userId = null;
        try {
            userId = getUserId();
        } catch (Exception e) {
            log.info("未获取到用户信息，获取通用样式");
        }
        response.setHeader("content-Type", "text/css; charset=utf-8");
        if (userId != null) {
            SysUserSetting setting = sysUserSettingService.selectByUserId(userId);
            if (setting != null && !StringUtils.isEmpty(setting.getTheme())) {
                byte[] bytes = OssUtils.readBytes(setting.getTheme());
                if (bytes != null) {
                    response.getOutputStream().write(bytes);
                    return;
                }
            }
        }
        response.getOutputStream().write("".getBytes(StandardCharsets.UTF_8));
    }
}
