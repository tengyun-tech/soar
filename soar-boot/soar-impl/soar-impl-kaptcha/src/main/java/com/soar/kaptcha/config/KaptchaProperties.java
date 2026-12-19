package com.soar.kaptcha.config;

import com.soar.kaptcha.cache.CacheType;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

/**
 * 验证码属性配置
 *
 * @author apple
 * @date 2022/03/23
 */
@ConfigurationProperties(prefix = KaptchaProperties.PREFIX)
@Data
public class KaptchaProperties {
    public static final String PREFIX = "kaptcha";
    /**
     * 验证码类型
     */
    private KaptchaType type = KaptchaType.DEFAULT;

    /**
     * 宽度
     */
    private Integer width = 160;
    /**
     * 高度
     */
    private Integer height = 60;

    /**
     * 是否区分大小写
     */
    private boolean caseSensitivity = false;
    /**
     * 内容
     */
    @NestedConfigurationProperty
    private Content content = new Content();
    /**
     * 背景色
     */
    @NestedConfigurationProperty
    private BackgroundColor backgroundColor = new BackgroundColor();
    /**
     * 字体
     */
    @NestedConfigurationProperty
    private Font font = new Font();
    /**
     * 边框
     */
    @NestedConfigurationProperty
    private Border border = new Border();
    /**
     * 干扰
     */
    @NestedConfigurationProperty
    private Noise noise = new Noise();
    /**
     * 图片样式
     */
    @NestedConfigurationProperty
    private Obscurificator obscurificator = new Obscurificator();

    /**
     * 缓存
     */
    @NestedConfigurationProperty
    private KaptchaCache cache = new KaptchaCache();

    /**
     * 验证码存储器属性配置
     *
     * @author apple
     * @date 2022/03/23
     */
    @Data
    @ConfigurationProperties(prefix = KaptchaCache.PREFIX)
    public static class KaptchaCache {
        public static final String PREFIX = "kaptcha.cache";
        /**
         * 验证码默认超时时间为10分钟
         */
        private long cacheTimeOut = 10 * 60 * 1000L;
        /**
         * 缓存存储类型
         */
        private CacheType type = CacheType.SESSION;
    }
}




