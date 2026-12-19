package com.soar.system.controller;

import com.alibaba.fastjson.JSONObject;
import com.soar.auth.controller.SecurityController;
import com.soar.auth.utils.SecurityUtil;
import com.soar.common.constants.Constants;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.service.IEmailService;
import com.soar.core.annotation.Log;
import com.soar.core.config.ProjectConfig;
import com.soar.core.exception.NoAuthException;
import com.soar.core.exception.business.BusinessException;
import com.soar.crypto.PasswordEncoder;
import com.soar.kaptcha.adapter.Kaptcha;
import com.soar.kaptcha.adapter.impl.PhoneKaptchaImpl;
import com.soar.system.domain.SysApp;
import com.soar.system.domain.SysArea;
import com.soar.system.domain.SysUser;
import com.soar.system.domain.SysUserSetting;
import com.soar.system.service.*;
import com.soar.system.service.impl.SysUserSettingServiceImpl;
import com.soar.system.utils.AvatarHelper;
import com.soar.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * 验证码控制器，不需要鉴权可访问
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/common")
@Tag(name = "通用信息")
@RequiredArgsConstructor
@Slf4j
@Validated
public class CommonController extends SecurityController {
    @Resource
    private Kaptcha kaptcha;
    private final ISysAppService sysAppService;
    private final ISysParamService configService;
    private final IEmailService emailService;
    private final ISysUserService sysUserService;
    private final PasswordService passwordService;
    private final ISysAreaService sysAreaService;
    private final PhoneKaptchaImpl phoneKaptchaImpl;
    @Autowired
    private SysUserSettingServiceImpl sysUserSettingServiceImpl;

    /**
     * 生成图形验证码
     */
    @GetMapping(value = "/captchaImage")
    @Operation(summary = "生成图形验证码")
    public TypedResult<Object> getKaptchaImage() {
        return TypedResult.success(kaptcha.writeBase64Code());
    }

    /**
     * 发送手机验证码
     *
     * @param phone 手机号
     */
    @PostMapping(value = "/captchaPhone")
    @Operation(summary = "发送手机验证码", parameters = {@Parameter(name = "phone", description = "手机号", required = true)})
    public TypedResult<Boolean> getKaptchaPhone(@RequestParam("phone") @NotBlank String phone) {
        Object ret = this.phoneKaptchaImpl.sendPhoneCode(phone);
        boolean result = ret != null;
        if (result) {
            return TypedResult.success("发送成功", Boolean.TRUE);
        }
        return TypedResult.error("发送失败", Boolean.FALSE);
    }

    /**
     * 发送验证码到邮箱
     *
     * @param email 邮箱
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2025/1/9 22:33
     */
    @PostMapping("/email/code")
    @Operation(summary = "发送验证码到邮箱", parameters = {
            @Parameter(name = "email", description = "邮箱")
    })
    public TypedResult<Boolean> emailCode(@RequestParam("email") @NotBlank String email) {
        boolean result = emailService.sendCode(email);
        if (result) {
            return TypedResult.success(Boolean.TRUE);
        }
        return TypedResult.error("发送失败", Boolean.FALSE);
    }

    /**
     * 获取项目基本信息
     *
     * @return 项目基本信息
     */
    @GetMapping(value = "/getProjectInfo")
    @Operation(summary = "获取项目基本信息")
    public TypedResult<JSONObject> getProjectInfo() {
        JSONObject data = (JSONObject) JSONObject.toJSON(ProjectConfig.getProjectInfo());
        if (data == null) {
            data = new JSONObject();
        }
        String skin = "";
        try {
            Long userId = getUserId();
            if (userId != null) {
                SysUserSetting userSetting = getUserSetting(getUserId());
                if (userSetting != null) {
                    skin = userSetting.getSkin();
                }
            }
        } catch (Exception e) {
            if (e instanceof NoAuthException) {
                log.info("未登录，匿名访问");
            } else {
                log.error(e.getMessage(), e);
            }
        }
        if (StringUtils.isEmpty(skin)) {
            skin = configService.selectByCode(Constants.DEFAULT_SKIN_CONFIG_KEY);
        }
        data.put("skin", skin);
        return TypedResult.success(data);
    }

    /**
     * 获取应用初始化数据
     *
     * @param appid  应用ID
     * @param appkey 应用KEY
     * @return 响应结果
     * @author apple
     * @date 2023/9/12 12:05
     */
    @GetMapping(value = "/initAppData")
    @Operation(summary = "获取应用初始化数据", parameters = {@Parameter(name = "appid", description = "应用ID", required = true), @Parameter(name = "appkey", description = "应用密钥", required = true)})
    public TypedResult<Map<String, Object>> initAppData(@RequestParam("appid") String appid, @RequestParam("appkey") String appkey) {
        SysApp app = this.sysAppService.selectByAppid(appid);
        if (app == null) {
            return TypedResult.error("appid不正确", null);
        }
        if (!appkey.equals(app.getAppkey())) {
            return TypedResult.error("appkey不正确", null);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("app", app);
        return TypedResult.success(data);
    }

    /**
     * 在线显示头像
     *
     * @param response 响应
     * @param userId   用户UID
     * @author apple
     * @date 2023/9/12 12:05
     */
    @GetMapping("/avatar/{userId}")
    @Operation(summary = "在线显示头像")
    public void showAvatar(HttpServletResponse response, @PathVariable("userId") Long userId) {
        AvatarHelper ah = new AvatarHelper(userId);
        ah.showAvatar(response);
    }

    /**
     * 密码加密
     *
     * @param password 密码
     * @param salt     盐
     * @return void
     * @author yangzn
     * @date 2023/9/18 21:12
     */
    @PostMapping("/encrypt/password")
    @Operation(summary = "密码加密", parameters = {@Parameter(name = "password", description = "密码"), @Parameter(name = "salt", description = "盐")})
    public String encryptPassword(@RequestParam("password") String password, @RequestParam("salt") String salt) {
        return PasswordEncoder.encode(password, salt);
    }

    /**
     * 使用手机重置密码
     *
     * @param phone    手机号
     * @param code     验证码
     * @param password 密码
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2025/1/10 12:28
     */
    @Log(title = "重置密码", businessType = BusinessType.UPDATE)
    @PostMapping("/resetpwd/phone")
    @Operation(summary = "使用手机重置密码", parameters = {
            @Parameter(name = "phone", description = "手机号", required = true),
            @Parameter(name = "code", description = "手机验证码", required = true),
            @Parameter(name = "password", description = "新密码，为空则使用系统默认密码")
    })
    public TypedResult<Boolean> resetPwdByPhone(
            HttpServletRequest request,
            @RequestParam("phone") String phone,
            @RequestParam("code") String code,
            @RequestParam(value = "password", required = false) String password) {
        String appid = getAppid(request);
        SysUser user = sysUserService.selectByPhone(phone);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.isSuperAdmin()) {
            throw new BusinessException("不允许修改超级管理员用户");
        }

        //校验验证码
        if (!this.phoneKaptchaImpl.validate(phone, code)) {
            throw new BusinessException("验证码不正确");
        }

        if (StringUtils.isEmpty(password)) {
            throw new BusinessException("密码不能为空");
        }
        user.setPassword(decryptPassword(appid, password));
        if (sysUserService.resetUserPwd(user.getId())) {
            logoutUser(user.getUserName());
            return TypedResult.success("密码设置成功", true);
        }
        return TypedResult.error("密码设置失败", false);
    }

    /**
     * 使用邮箱重置密码
     *
     * @param email    邮箱
     * @param code     验证码
     * @param password 密码
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2025/1/10 15:33
     */
    @Log(title = "重置密码", businessType = BusinessType.UPDATE)
    @PostMapping("/resetpwd/email")
    @Operation(summary = "使用邮箱重置密码", parameters = {
            @Parameter(name = "email", description = "邮箱"),
            @Parameter(name = "code", description = "验证码"),
            @Parameter(name = "password", description = "新密码")
    })
    public TypedResult<Boolean> resetPwdByEmail(
            HttpServletRequest request,
            @RequestParam("email") String email,
            @RequestParam("code") String code,
            @RequestParam("password") String password) {
        String appid = getAppid(request);
        SysUser user = sysUserService.selectByEmail(email);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.isSuperAdmin()) {
            throw new BusinessException("不允许修改超级管理员用户");
        }

        //校验验证码
        if (!emailService.isValidCode(email, code)) {
            throw new BusinessException("验证码不正确");
        }

        if (StringUtils.isEmpty(password)) {
            throw new BusinessException("密码不能为空");
        }
        //解密
        password = decryptPassword(appid, password);
        user.setPassword(password);
        if (sysUserService.resetUserPwd(user.getId())) {
            logoutUser(user.getUserName());
            return TypedResult.success("密码设置成功", true);
        }
        return TypedResult.error("密码设置失败", false);
    }

    /**
     * 获取籍贯列表
     *
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2025/1/12 20:31
     */
    @GetMapping("nativePlace")
    @Operation(summary = "获取籍贯列表")
    public TypedResult<TypedListData<SysArea>> nativePlace() {
        List<SysArea> areas = sysAreaService.selectList(null, null, 0, null, null, null);
        return TypedResult.list(areas, areas.size());
    }

    protected SysUserSetting getUserSetting(Long userId) {
        return sysUserSettingServiceImpl.selectByUserId(userId);
    }

    protected String getAppid(HttpServletRequest request) {
        return SecurityUtil.getAppid(request);
    }

    protected String decryptPassword(String appid, String password) {
        return passwordService.decrypt(appid, password);
    }

    protected void logoutUser(String userName) {
        SecurityUtil.logoutUsersByUserName(userName);
    }
}
