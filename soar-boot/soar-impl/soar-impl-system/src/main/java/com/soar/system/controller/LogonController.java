package com.soar.system.controller;


import com.soar.auth.utils.SecurityUtil;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.common.service.IEmailService;
import com.soar.core.base.BaseController;
import com.soar.core.exception.PasswordException;
import com.soar.crypto.password.StrongLevel;
import com.soar.crypto.password.StrongLevelUtil;
import com.soar.system.domain.SysApp;
import com.soar.system.domain.SysUser;
import com.soar.system.enums.ParamKey;
import com.soar.system.service.ISysAppService;
import com.soar.system.service.ISysParamService;
import com.soar.system.service.ISysUserService;
import com.soar.system.service.PasswordService;
import com.soar.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * 用户注册控制器
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@Tag(name = "登录鉴权")
@RequiredArgsConstructor
public class LogonController extends BaseController {

    private final ISysUserService userService;
    private final ISysAppService sysAppService;

    private final ISysParamService sysParamService;

    private final PasswordService passwordService;
    private final IEmailService emailService;

    /**
     * 手机号快捷注册
     *
     * @param phone    手机号
     * @param code     手机验证码
     * @param userType 用户类型
     * @return 响应结果
     * @author apple
     * @date 2023/5/8 09:41
     */
    @PostMapping("/logon/phone")
    @Operation(summary = "通过手机号快捷注册", parameters = {
            @Parameter(name = "phone", description = "手机号", required = true),
            @Parameter(name = "code", description = "验证码", required = true),
            @Parameter(name = "userType", description = "用户类型")
    })
    public TypedResult<SysUser> logon_phone(HttpServletRequest request,
                                            @RequestParam("phone") String phone,
                                            @RequestParam("code") String code,
                                            @RequestParam("userType") String userType) {
        String appid = SecurityUtil.getAppid(request);
        if (StringUtils.isEmpty(appid)) {
            return TypedResult.error(ErrorCode.INVALID_PARAM, "appid不能为空", null);
        }
        if (StringUtils.isEmpty(code)) {
            return TypedResult.error(ErrorCode.INVALID_PARAM, "验证码不能为空", null);
        }
        SysApp app = this.sysAppService.selectByAppid(appid);
        if (app == null) {
            return TypedResult.error(ErrorCode.INVALID_PARAM, "非法的appid", null);
        }

        if (StringUtils.isEmpty(userType)) {
            userType = app.getType();
        }

        SysUser user = new SysUser();
        user.setUserType(userType);
        user.setUserName(phone);
        user.setName(phone);
        user.setPhoneNumber(phone);
        user.setStatus(SysUser.STATUS_1);
        try {
            userService.logonPhone(user, code);
            user.clearSecret();
            return TypedResult.success(user);
        } catch (Exception e) {
            return TypedResult.error(ErrorCode.ERROR_BIZ_UNKNOWN, e.getMessage(), null);
        }
    }

    /**
     * 账号注册
     *
     * @param userName 账号
     * @param key      验证码key，防止批量注册账号
     * @param code     验证码
     * @param password 密码
     * @param userType 用户类型
     * @return 响应结果
     * @author apple
     * @date 2022/6/30 23:58
     */
    @PostMapping("/logon/user")
    @Operation(summary = "通过账号注册", parameters = {
            @Parameter(name = "userName", description = "用户名", required = true),
            @Parameter(name = "phone", description = "手机号"),
            @Parameter(name = "email", description = "邮箱"),
            @Parameter(name = "key", description = "验证码key", required = true),
            @Parameter(name = "code", description = "验证码", required = true),
            @Parameter(name = "password", description = "密码", required = true),
            @Parameter(name = "userType", description = "用户类型")
    })
    public TypedResult<SysUser> logon_user(HttpServletRequest request,
                                           @RequestParam("userName") String userName,
                                           @RequestParam(value = "phone", required = false) String phone,
                                           @RequestParam(value = "email", required = false) String email,
                                           @RequestParam("key") String key,
                                           @RequestParam("code") String code,
                                           @RequestParam("password") String password,
                                           @RequestParam(value = "userType", required = false) String userType) {
        String appid = SecurityUtil.getAppid(request);
        if (StringUtils.isEmpty(appid)) {
            return TypedResult.error(ErrorCode.INVALID_PARAM, "appid不能为空", null);
        }
        if (StringUtils.isEmpty(code)) {
            return TypedResult.error(ErrorCode.INVALID_PARAM, "验证码不能为空", null);
        }

        //通过appid获取解密公钥,解密密码,得到明文密码
        SysApp app = this.sysAppService.selectByAppid(appid);
        if (app == null) {
            return TypedResult.error(ErrorCode.INVALID_PARAM, "非法的appid", null);
        }
        try {
            password = passwordService.decrypt(app, password);
        } catch (PasswordException e) {
            return TypedResult.error(e.getErrorCode(), "", null);
        }

        if (StringUtils.isEmpty(password)) {
            return TypedResult.error(ErrorCode.INVALID_PARAM, "密码不能为空", null);
        }
        //验证码校验
        if (!emailService.isValidCode(key, code)) {
            return TypedResult.error("验证码不正确", null);
        }

        //验证密码强度Sy
        Integer level = sysParamService.getParamInt(ParamKey.SYS_PASSWORD_STRONG_LEVEL);
        StrongLevel sl = StrongLevel.from(level);
        if (sl == null) {
            return TypedResult.error(ErrorCode.ERROR_PASSWORD_STRONG_NOT_CONFIG, "", null);
        }
        if (!StrongLevelUtil.isMatch(password, sl)) {
            return TypedResult.error(ErrorCode.ERROR_PASSWORD_STRONG_LEVEL, "", null);
        }

        if (StringUtils.isEmpty(userType)) {
            userType = app.getType();
        }

        SysUser user = new SysUser();
        user.setUserType(userType);
        user.setUserName(userName);
        user.setName(userName);
        user.setPassword(password);
        user.setPhoneNumber(phone);
        user.setEmail(email);
        user.setRemark("注册接口");
        user.setStatus(SysUser.STATUS_1);

        try {
            userService.logon(user);
            user.clearSecret();
            return TypedResult.success(user);
        } catch (Exception e) {
            return TypedResult.error(ErrorCode.ERROR_BIZ_UNKNOWN, e.getMessage(), null);
        }
    }

}
