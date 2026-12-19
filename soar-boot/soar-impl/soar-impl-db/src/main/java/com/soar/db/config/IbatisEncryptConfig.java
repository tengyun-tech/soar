package com.soar.db.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mybatis.encrypt")
@Data
public class IbatisEncryptConfig {
    private boolean enable;
    private SM4Properties SM4;
    @Data
    public static class SM4Properties{
        private String accessKey;
        private String secretKey;
    }
}
