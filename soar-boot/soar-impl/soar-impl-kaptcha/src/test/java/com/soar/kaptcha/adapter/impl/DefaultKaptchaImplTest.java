package com.soar.kaptcha.adapter.impl;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.soar.kaptcha.cache.KaptchaCache;
import com.soar.kaptcha.cache.manager.KaptchaCacheManager;
import com.soar.kaptcha.config.KaptchaProperties;
import org.junit.jupiter.api.Assertions;
import com.soar.kaptcha.exception.KaptchaCacheException;
import com.soar.kaptcha.exception.KaptchaRenderException;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefaultKaptchaImplTest {

    @Test
    void propertiesProvideDefaultCacheConfiguration() {
        KaptchaProperties properties = new KaptchaProperties();

        Assertions.assertNotNull(properties.getCache());
        Assertions.assertEquals(10 * 60 * 1000L, properties.getCache().getCacheTimeOut());
    }

    @Test
    void renderWrapsImageFailureWithOriginalCause() {
        DefaultKaptcha defaultKaptcha = mock(DefaultKaptcha.class);
        KaptchaCacheManager cacheManager = mock(KaptchaCacheManager.class);
        KaptchaCache cache = mock(KaptchaCache.class);
        KaptchaProperties properties = new KaptchaProperties();
        RuntimeException imageFailure = new RuntimeException("image failed");

        when(defaultKaptcha.createText()).thenReturn("abc123");
        when(cacheManager.getCache("KAPTCHA_DEFAULT")).thenReturn(cache);
        when(defaultKaptcha.createImage("abc123")).thenThrow(imageFailure);

        DefaultKaptchaImpl impl = new DefaultKaptchaImpl(defaultKaptcha, cacheManager, properties);

        assertThatThrownBy(() -> impl.render("key"))
                .isInstanceOf(KaptchaRenderException.class)
                .hasCause(imageFailure);
    }

    @Test
    void renderSurfacesCacheFailureAsCacheException() {
        DefaultKaptcha defaultKaptcha = mock(DefaultKaptcha.class);
        KaptchaCacheManager cacheManager = mock(KaptchaCacheManager.class);
        KaptchaCache cache = mock(KaptchaCache.class);
        KaptchaProperties properties = new KaptchaProperties();
        RuntimeException cacheFailure = new RuntimeException("redis down");

        when(defaultKaptcha.createText()).thenReturn("abc123");
        when(cacheManager.getCache("KAPTCHA_DEFAULT")).thenReturn(cache);
        org.mockito.Mockito.doThrow(cacheFailure).when(cache).saveKaptcha("key", "abc123");

        DefaultKaptchaImpl impl = new DefaultKaptchaImpl(defaultKaptcha, cacheManager, properties);

        assertThatThrownBy(() -> impl.render("key"))
                .isInstanceOf(KaptchaCacheException.class)
                .hasCause(cacheFailure);
    }
}
