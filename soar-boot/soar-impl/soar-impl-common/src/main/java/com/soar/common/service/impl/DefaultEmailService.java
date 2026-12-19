package com.soar.common.service.impl;

import com.soar.common.service.IEmailService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DefaultEmailService implements IEmailService {
    @Override
    public void sendSimpleMessage(String to, String subject, String text) {

    }

    @Override
    public void sendHtmlMessage(String to, String subject, String text) {

    }

    @Override
    public boolean sendCode(String email) {
        return false;
    }

    @Override
    public boolean isValidCode(String email, String code) {
        return false;
    }
}
