package com.soar.fstore;

import com.aliyun.oss.OSS;
import com.soar.fstore.disk.DiskConditional;
import com.soar.fstore.disk.DiskConfig;
import com.soar.fstore.disk.DiskStoreService;
import com.soar.fstore.minio.MinioConditional;
import com.soar.fstore.minio.MinioConfig;
import com.soar.fstore.minio.MinioStoreService;
import com.soar.fstore.oss.OssClientFactoryBean;
import com.soar.fstore.oss.OssConditional;
import com.soar.fstore.oss.OssConfig;
import com.soar.fstore.oss.OssStoreService;
import io.minio.MinioClient;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

/**
 * 文件服务自动注入
 *
 * @author apple
 * @date 2022/03/23
 */
@Configuration
@EnableConfigurationProperties(FStoreConfig.class)
@Slf4j
public class FStoreAutoConfiguration {

    @Configuration
    @ConditionalOnClass({MinioClient.class})
    @ConditionalOnProperty(prefix = FStoreConfig.PREFIX, name = "enable", havingValue = "true")
    @AllArgsConstructor
    static class MinioStoreConfiguration {
        private FStoreConfig fStoreConfig;

        @Conditional(MinioConditional.class)
        @Bean
        @ConditionalOnMissingBean
        public IFStoreService iFStoreServiceFactory(MinioClient minioClient, MinioConfig minioConfig) {
            log.info("MinioStoreService 初始化...");
            return new MinioStoreService(minioClient, minioConfig, fStoreConfig.getFileCacheMaxTime());
        }
    }

    @Configuration
    @ConditionalOnClass({OSS.class, OssClientFactoryBean.class})
    @ConditionalOnProperty(prefix = FStoreConfig.PREFIX, name = "enable", havingValue = "true")
    @AutoConfigureAfter({OssClientFactoryBean.class})
    @AllArgsConstructor
    static class OssStoreConfiguration {
        private FStoreConfig fStoreConfig;

        @Conditional(OssConditional.class)
        @Bean
        @ConditionalOnMissingBean
        public IFStoreService iResourceServiceFactory(OSS oss, OssConfig ossConfig) {
            log.info("OssStoreService 初始化...");
            return new OssStoreService(oss, ossConfig, this.fStoreConfig.getFileCacheMaxTime());
        }
    }

    @Configuration
    @AllArgsConstructor
    static class DiskStoreConfiguration {
        @Conditional(DiskConditional.class)
        @Bean
        @ConditionalOnMissingBean
        public IFStoreService iFStoreServiceFactory(DiskConfig diskConfig) {
            log.info("DiskStoreService 初始化...");
            return new DiskStoreService(diskConfig);
        }
    }

}
