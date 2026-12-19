package com.soar.common.service.impl;

import com.soar.cache.redis.ICacheService;
import com.soar.common.service.IEmailService;
import com.soar.util.CodeUtil;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.util.concurrent.TimeUnit;

@Slf4j
public class EmailService implements IEmailService {

    private final JavaMailSenderImpl emailSender;
    private final ICacheService cacheService;

    public EmailService(JavaMailSenderImpl emailSender, ICacheService cacheService) {
        this.emailSender = emailSender;
        this.cacheService = cacheService;
    }

    public void sendSimpleMessage(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(emailSender.getUsername());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            emailSender.send(message);
            log.debug("发送邮件到" + to + "成功！");
        } catch (MailException e) {
            log.error("发送邮件到" + to + "失败！", e);
            if (e.getMessage() != null && e.getMessage().contains("550 Invalid User:")) {
                throw new RuntimeException("无效的邮箱地址");
            }
            throw e;
        }
    }

    public void sendHtmlMessage(String to, String subject, String text) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(emailSender.getUsername());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, true);
            emailSender.send(message);
            log.debug("发送邮件到" + to + "成功！");
        } catch (MailException | MessagingException e) {
            log.error("发送邮件到" + to + "失败！", e);
            if (e.getMessage() != null && e.getMessage().contains("550 Invalid User:")) {
                throw new RuntimeException("无效的邮箱地址");
            }
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * 发送验证码
     *
     * @param email 邮箱
     * @return boolean
     * @author Tengyun Tech
     * @date 2025/1/9 22:36
     */
    public boolean sendCode(String email) {
        String code = CodeUtil.genCode(6);
        cacheService.set("EMAIL_CODE_" + email, code, 5L, TimeUnit.MINUTES);
        sendSimpleMessage(email, "验证码：" + code, "您的验证码是：" + code + "，此验证码在5分钟后失效，请及时使用。");
        return true;
    }

    /**
     * 验证邮箱验证码是否正确
     *
     * @param email 邮箱
     * @param code  验证码
     * @return boolean
     * @author Tengyun Tech
     * @date 2025/1/9 22:46
     */
    public boolean isValidCode(String email, String code) {
        String originCode = cacheService.get("EMAIL_CODE_" + email);
        return code != null && code.equals(originCode);
    }
}
