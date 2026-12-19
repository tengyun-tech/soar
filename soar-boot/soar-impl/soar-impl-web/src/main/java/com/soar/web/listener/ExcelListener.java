package com.soar.web.listener;

import cn.afterturn.easypoi.cache.manager.POICacheManager;
import cn.afterturn.easypoi.cache.manager.FileLoaderImpl;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * Excel 工具修改文件加载器的监听
 *
 * @author apple
 * @date 2022/03/23
 */
@Component
public class ExcelListener implements ApplicationListener<ApplicationReadyEvent> {

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        POICacheManager.setFileLoader(new FileLoaderImpl());
    }
}
