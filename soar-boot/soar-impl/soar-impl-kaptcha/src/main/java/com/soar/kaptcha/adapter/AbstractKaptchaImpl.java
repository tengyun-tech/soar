package com.soar.kaptcha.adapter;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.soar.kaptcha.KaptchaCode;
import com.soar.kaptcha.cache.manager.KaptchaCacheManager;
import com.soar.kaptcha.config.KaptchaProperties;
import com.soar.kaptcha.exception.KaptchaException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;

/**
 * 默认随机验证码实现类
 *
 * @author apple
 * @date 2022/03/23
 */
public abstract class AbstractKaptchaImpl implements Kaptcha {
    private static final Logger log = LoggerFactory.getLogger(AbstractKaptchaImpl.class);

    /**
     * 验证码产生器
     */
    protected final DefaultKaptcha defaultKaptcha;
    /**
     * 验证码缓存管理器
     */
    protected KaptchaCacheManager kaptchaCacheManager;
    /**
     * 验证码配置
     */
    protected final KaptchaProperties kaptchaProperties;

    public AbstractKaptchaImpl(DefaultKaptcha defaultKaptcha, KaptchaProperties kaptchaProperties) {
        this.defaultKaptcha = defaultKaptcha;
        this.kaptchaProperties = kaptchaProperties;
    }


    @Override
    public KaptchaCode render() {
        String uuid = UUID.randomUUID().toString();
        BufferedImage image = render(uuid);
        KaptchaCode kaptchaCode = new KaptchaCode();
        kaptchaCode.setCodeBufferedImage(image);
        kaptchaCode.setKey(uuid);
        return kaptchaCode;
    }

    @Override
    public String writeImageCode(HttpServletResponse response) {
        KaptchaCode kaptchaCode = render();
        ServletOutputStream out = null;
        try {
            response.setDateHeader("Expires", 0);
            response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
            response.addHeader("Cache-Control", "post-check=0, pre-check=0");
            response.setHeader("Pragma", "no-cache");
            response.setHeader("key", kaptchaCode.getKey());
            response.setContentType("image/jpeg");

            out = response.getOutputStream();
            ImageIO.write(kaptchaCode.getCodeBufferedImage(), "jpg", out);
            out.flush();
        } catch (Exception e) {
            throw new KaptchaException(e);
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
            } catch (IOException ignored) {
            }
        }
        return kaptchaCode.getKey();
    }

    @Override
    public KaptchaCode writeBase64Code() {
        KaptchaCode kaptchaCode = render();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            ImageIO.write(kaptchaCode.getCodeBufferedImage(), "jpg", outputStream);
            kaptchaCode.setBase64Image("data:image/jpg;base64," + Base64.getEncoder().encodeToString(outputStream.toByteArray()));
            kaptchaCode.setCodeBufferedImage(null);
        } catch (IOException e) {
            log.warn("生成 Base64 验证码失败: key={}", kaptchaCode.getKey(), e);
        }
        return kaptchaCode;
    }

    @Override
    public KaptchaCode sendPhoneCode(String phone){
        return null;
    }


    @Override
    public void setCacheManager(KaptchaCacheManager kaptchaCacheManager) {
        this.kaptchaCacheManager = kaptchaCacheManager;
    }
}
