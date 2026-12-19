package com.soar.job.task;

import com.soar.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 定时任务调度测试
 *
 * @author apple
 * @date 2022/03/23
 */
@Component("demoTask")
public class DemoTask {
    private static final Logger log = LoggerFactory.getLogger(DemoTask.class);

    public void runMultipleParams(String s, Boolean b, Long l, Double d, Integer i) {
        log.info(
            "执行多参方法： 字符串类型{}，布尔类型{}，长整型{}，浮点型{}，整形{}",
            s,
            b,
            l,
            d,
            i
        );
    }

    public void runParams(String params) {
        log.info("执行有参方法：{}", params);
    }

    public void runNoParams() {
        log.info("执行无参方法");
    }
}
