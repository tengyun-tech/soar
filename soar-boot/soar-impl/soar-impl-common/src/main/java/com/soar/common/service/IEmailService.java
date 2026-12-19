package com.soar.common.service;

public interface IEmailService {
    void sendSimpleMessage(String to, String subject, String text);

    void sendHtmlMessage(String to, String subject, String text);

    boolean sendCode(String email);

    boolean isValidCode(String email, String code);
}
