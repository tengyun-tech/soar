package com.soar.system.domain;

import com.soar.common.model.OperLog;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 操作日志记录表 oper_log
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@Schema(description = "操作日志记录表 oper_log")
public class SysOperLog extends OperLog {
}
