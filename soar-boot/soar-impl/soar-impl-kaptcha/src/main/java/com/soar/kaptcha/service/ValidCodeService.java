package com.soar.kaptcha.service;

import com.soar.common.service.IEmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValidCodeService {
    private final IEmailService emailService;

    /**
     * 发送邮件验证码
     *
     * @param email 邮箱
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/10/29 15:25
     */
    public boolean sendCode(String email) {
        emailService.sendCode(email);
        return true;
    }

    /**
     * 验证邮件验证码
     *
     * @param email 邮箱
     * @param code  验证码
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/10/29 15:25
     */
    public boolean validCode(String email, String code) {
        return emailService.isValidCode(email, code);
    }
}
