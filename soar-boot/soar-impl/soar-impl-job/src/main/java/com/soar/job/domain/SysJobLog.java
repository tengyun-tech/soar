package com.soar.job.domain;


import cn.afterturn.easypoi.excel.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 定时任务调度日志表 sys_job_log
 *
 * @author apple
 * @date 2022/03/23
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "定时任务调度日志表 sys_job_log")
public class SysJobLog extends BaseModel<Long> {
    private static final long serialVersionUID = 1L;

    /**
     * 任务名称
     */
    @Excel(name = "任务名称", width = 20)
    @Schema(description = "任务名称")
    private String jobName;

    /**
     * 任务组名
     */
    @Excel(name = "任务组名", orderNum = "1", replace = {"默认_DEFAULT", "系统_SYSTEM"})
    @Schema(description = "任务组名")
    private String jobGroup;

    /**
     * 调用目标字符串
     */
    @Excel(name = "调用目标字符串", width = 50, orderNum = "2")
    @Schema(description = "调用目标字符串")
    private String invokeTarget;

    /**
     * 日志信息
     */
    @Excel(name = "日志信息", width = 50, orderNum = "3")
    @Schema(description = "日志信息")
    private String jobMessage;

    /**
     * 执行状态（0正常 1失败）
     */
    @Excel(name = "执行状态", orderNum = "4", replace = {"成功_0", "失败_1"})
    @Schema(description = "执行状态（0正常 1失败）")
    private String status;

    /**
     * 异常信息
     */
    @Excel(name = "异常信息", orderNum = "5")
    @Schema(description = "异常信息")
    private String exceptionInfo;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    private Date startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    private Date endTime;
    /**
     * 调用时间
     */
    @Excel(name = "调用时间", width = 30, orderNum = "5", format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "调用时间")
    private Date createdAt;
}
