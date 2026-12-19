package com.soar.fstore.disk;

import com.soar.fstore.FStoreConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * cos 配置
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ConfigurationProperties(prefix = DiskConfig.DISK_PREFIX)
@Component
public class DiskConfig {
    public static final String DISK_PREFIX = FStoreConfig.PREFIX +".disk";
    /**
     * 保存地址
     */
    private String basePath;
}
