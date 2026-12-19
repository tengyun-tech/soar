package com.soar.kaptcha.cache.impl;


import com.soar.kaptcha.cache.AbstractKaptchaCache;
import com.soar.kaptcha.config.KaptchaProperties;
import com.soar.kaptcha.exception.KaptchaTimeoutException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;


import static com.google.code.kaptcha.Constants.KAPTCHA_SESSION_DATE;

/**
 * session 存储实现
 *
 * @author apple
 * @date 2022/03/23
 */
@Slf4j
public class SessionKaptchaCache extends AbstractKaptchaCache {

    private HttpServletRequest request;

    public SessionKaptchaCache(KaptchaProperties.KaptchaCache cache, HttpServletRequest request) {
        super(cache);
        this.request = request;
    }

    @Override
    public void saveKaptcha(String key, String code) {
        HttpSession session = request.getSession();
        session.setAttribute(getPrefix() + ":" + key, code);
        session.setAttribute(KAPTCHA_SESSION_DATE, System.currentTimeMillis() + getKaptchaCacheProperties().getCacheTimeOut());
    }

    @Override
    public String getKaptcha(String key) {
        HttpSession session = request.getSession();
        Object attribute = session.getAttribute(KAPTCHA_SESSION_DATE);
        if (!ObjectUtils.isEmpty(attribute)) {
            Long timeout = (Long) attribute;
            if (timeout >= System.currentTimeMillis()) {
                return (String) session.getAttribute(getPrefix() + ":" + key);
            } else {
                throw new KaptchaTimeoutException();
            }
        } else {
            throw new KaptchaTimeoutException();
        }
    }

    @Override
    public void removeKaptcha(String key) {
        HttpSession session = request.getSession();
        session.removeAttribute(getPrefix() + ":" + key);
    }
}
