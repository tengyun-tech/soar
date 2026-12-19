package com.soar.job.listener;

import com.soar.job.service.SysJobService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class InitJobDataListener {

    private final SysJobService sysJobService;
    public InitJobDataListener(SysJobService sysJobService){
        this.sysJobService = sysJobService;
    }

    @EventListener
    @Async
    public void onApplicationEvent(ApplicationReadyEvent event) throws SchedulerException {
        log.info("开始初始化定时任务...");
        this.sysJobService.init();
        log.info("定时任务初始化完成");
    }
}
