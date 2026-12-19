package com.soar.kaptcha.controller;

import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.common.service.IEmailService;
import com.soar.util.spring.SpringUtils;
import com.soar.kaptcha.KaptchaCode;
import com.soar.kaptcha.adapter.Kaptcha;
import com.soar.kaptcha.adapter.impl.PhoneKaptchaImpl;
import com.soar.sms.ISmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/kaptcha")
@RequiredArgsConstructor
@Tag(name = "验证码")
public class KaptchaController {
    private final Kaptcha kaptcha;
    private final PhoneKaptchaImpl phoneKaptchaImpl;
    private final IEmailService emailService;

    /**
     * 生成图形验证码
     *
     * @return
     */
    @GetMapping(value = "/captchaImage")
    @Operation(summary = "生成图形验证码")
    public TypedResult<KaptchaCode> getKaptchaImage() {
        return TypedResult.success(kaptcha.writeBase64Code());
    }

    /**
     * 发送手机验证码
     *
     * @param phone
     * @return
     */
    @PostMapping(value = "/captchaPhone")
    @Operation(summary = "发送手机验证码", parameters = {
            @Parameter(name = "phone", description = "手机号", required = true)
    })
    public TypedResult<Void> getKaptchaPhone(
            @RequestParam("phone") String phone) {
        ISmsService smsService = resolveSmsService();
        if (smsService == null) {
            return TypedResult.error(ErrorCode.ERROR, "发送手机验证码功能未开启", null);
        }
        KaptchaCode ret = this.phoneKaptchaImpl.sendPhoneCode(phone);
        boolean result = ret != null;
        return result
                ? TypedResult.success("发送成功", null)
                : TypedResult.error(ErrorCode.ERROR, "发送失败", null);
    }

    /**
     * 发送邮箱验证码
     *
     * @param email 邮箱地址
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2025/8/19 14:52
     */
    @Operation(summary = "发送邮箱验证码", parameters = {
            @Parameter(name = "email", description = "邮箱", required = true)
    })
    @PostMapping(value = "/captchaEmail")
    public TypedResult<Void> getKaptchaEmail(@RequestParam("email") String email) {
        boolean result = emailService.sendCode(email);
        return result
                ? TypedResult.success("发送成功", null)
                : TypedResult.error(ErrorCode.ERROR, "发送失败", null);
    }

    protected ISmsService resolveSmsService() {
        return SpringUtils.getBean(ISmsService.class);
    }
}
