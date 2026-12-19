package com.soar.db.configuration;

import com.alibaba.druid.spring.boot3.autoconfigure.DruidDataSourceAutoConfigure;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;


/**
 * 程序注解配置，暂时不用
 * 配置了@MapperScan则Mapper文件的@Mapper注解可以省略，@EnableTransactionManagement可以不用配置，默认是开启的
 *
 * @author apple
 * @date 2022/03/23
 */
@Configuration
@AutoConfigureAfter(DruidDataSourceAutoConfigure.class)
@ConditionalOnBean(DataSource.class)
// 表示通过aop框架暴露该代理对象,AopContext能够访问
@EnableAspectJAutoProxy(exposeProxy = true)
// 指定要扫描的Mapper类的包的路径
@MapperScan({"com.*.*.*.mapper","com.*.*.mapper","com.*.mapper"})
@EnableTransactionManagement
@Slf4j
public class MyBatisConfiguration {
    @PostConstruct
    public void init(){
        log.info("init MyBatis Mapper");
    }
}
