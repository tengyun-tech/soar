package com.soar.db.encrypt;

import com.soar.db.config.IbatisEncryptConfig;
import com.soar.crypto.CipherTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;


@Slf4j
@Configuration
@EnableConfigurationProperties({IbatisEncryptConfig.class})
@ConditionalOnProperty(name = "mybatis.encrypt.enable", havingValue = "true")
public class IbatisHandlerConfiguration {
    private final IbatisEncryptConfig ibatisEncryptConfig;

    public IbatisHandlerConfiguration(IbatisEncryptConfig ibatisEncryptConfig) {
        this.ibatisEncryptConfig = ibatisEncryptConfig;
        IbatisEncryptHandler.key = CipherTool.createSecondKey(this.ibatisEncryptConfig.getSM4().getAccessKey(),
                this.ibatisEncryptConfig.getSM4().getSecretKey());
        log.info("----------ibatisHandlerConfiguration loading-----------");
    }
}
