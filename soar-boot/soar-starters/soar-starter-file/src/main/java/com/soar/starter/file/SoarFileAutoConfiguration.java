package com.soar.starter.file;

import com.soar.fstore.FStoreAutoConfiguration;
import com.soar.fstore.disk.DiskConfig;
import com.soar.fstore.minio.MinioConfig;
import com.soar.fstore.oss.OssConfig;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@EnableConfigurationProperties({
        MinioConfig.class,
        OssConfig.class
})
@Import({
        DiskConfig.class,
        FStoreAutoConfiguration.class
})
public class SoarFileAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "soarFileStarterDescriptor")
    public SoarStarterDescriptor soarFileStarterDescriptor() {
        return new SoarStarterDescriptor(
                "soar-starter-file",
                "File Starter",
                "Disk, MinIO and OSS file storage integration support"
        );
    }
}
