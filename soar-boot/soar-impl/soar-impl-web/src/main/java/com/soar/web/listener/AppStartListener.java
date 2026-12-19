package com.soar.web.listener;

import com.soar.core.config.ProjectConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 程序启动监听器
 *
 * @author apple
 * @date 2022/03/23
 */
@Component
@Slf4j
public class AppStartListener {

    @EventListener
    @Async
    public void onApplicationEvent(ApplicationReadyEvent event) {
        printJVMMemoryStat();
        printProjectInfo();
    }

    /**
     * 打印项目基本信息
     */
    private void printProjectInfo() {
        log.info("project info:{}", ProjectConfig.getProjectInfo());
    }

    /**
     * 打印内存信息
     */
    private void printJVMMemoryStat() {
        Runtime runtime = Runtime.getRuntime();
        float maxMemory = runtime.maxMemory() / (1024 * 1024);
        float usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024;
        log.info(String.format("JVM memory (used/max): %.2fMB / %.2fMB", usedMemory, maxMemory));
    }
}
