package com.soar.fstore;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 资源访问配置
 *
 * @author apple
 * @date 2022/03/23
 */
@ConfigurationProperties(prefix = FStoreConfig.PREFIX)
@Data
public class FStoreConfig {
    public static final String PREFIX = "fstore";

    /**
     * 是否开启文件服务器存储文件
     */
    private boolean enable = false;
    /**
     * 是否开启缓存
     */
    private boolean cacheEnable = false;

    /**
     * 访问路径缓存时间
     */
    private int fileCacheMaxTime;
    /**
     * 文件大小限制，单位MB
     */
    private int maxSize;

    /**
     * 图片服务器类型
     */
    private FStoreType storeType;
}
