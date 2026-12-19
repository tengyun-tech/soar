package com.soar.report.ureport;

import com.bstek.ureport.definition.datasource.BuildinDatasource;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

import javax.sql.DataSource;
import java.sql.Connection;

@ImportResource("classpath:ureport-console-context.xml")
@Configuration
@Slf4j
@EnableAutoConfiguration
public class UReportConfig implements BuildinDatasource {
    @Resource
    private DataSource dataSource;

    @Override
    public String name() {
        return "ReportSource";
    }

    @Override
    public Connection getConnection() {
        try {
            return dataSource.getConnection();
        } catch (Exception e) {
            log.error("Ureport数据源获取连接失败", e);
        }
        return null;
    }
}
