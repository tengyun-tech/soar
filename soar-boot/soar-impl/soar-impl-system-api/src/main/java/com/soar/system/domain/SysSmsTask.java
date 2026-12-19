package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.soar.common.model.BaseModel;
import com.soar.system.consts.SystemSensitiveMasking;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 系统短信任务表 sys_sms_task
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统短信任务")
public class SysSmsTask extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;

	/**
	 * 任务记录ID
	 */
	@Schema(description = "任务记录ID")
	private String taskId;

	/**
	 * 任务名称
	 */
	@Excel(name = "任务名称")
	@Schema(description = "任务名称")
	private String taskName;

	/**
	 * 模板记录ID
	 */
	@Schema(description = "模板记录ID")
	private String templateId;

	/**
	 * 模板参数数据
	 */
	@Excel(name = "模板参数数据")
	@Schema(description = "模板参数数据")
	private String templateParamsData;

	/**
	 * 接收手机号码
	 */
	@Excel(name = "接收手机号码")
	@Schema(description = "接收手机号码")
	private String recipientPhone;


	/**
	 * 任务状态
	 */
	@Excel(name = "任务状态")
	@Schema(description = "任务状态")
	private String status;
	/**
	 * 定时发送
	 */
	@Excel(name = "定时发送")
	@Schema(description = "定时发送")
	private String delayedState;
	/**
	 * 发送时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "发送时间", format = "yyyy-MM-dd HH:mm:ss", width = 30)
	@Schema(description = "发送时间")
	private Date delayedTime;

	public SysSmsTask maskSensitive() {
		this.recipientPhone = SystemSensitiveMasking.maskPhoneNumber(this.recipientPhone);
		return this;
	}
}
