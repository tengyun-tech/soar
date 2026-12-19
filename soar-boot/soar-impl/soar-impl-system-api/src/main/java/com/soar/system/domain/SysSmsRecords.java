package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import com.soar.system.consts.SystemSensitiveMasking;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统短信记录表 sys_sms_records
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统短信记录")
public class SysSmsRecords extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 模板记录ID
	 */
	@Schema(description = "模板记录ID")
	private String templateId;
	/**
	 * 任务记录ID
	 */
	@Schema(description = "任务记录ID")
	private String taskId;
	/**
	 * 接收手机号
	 */
	@Excel(name = "接收手机号")
	@Schema(description = "接收手机号")
	private String recipientPhone;
	/**
	 * 短信内容
	 */
	@Excel(name = "短信内容")
	@Schema(description = "短信内容")
	private String content;
	/**
	 * 错误描述
	 */
	@Excel(name = "错误描述")
	@Schema(description = "错误描述")
	private String errorMessage;
	/**
	 * 状态
	 */
	@Excel(name = "状态")
	@Schema(description = "状态")
	private String status;

	/**
	 * 回执ID
	 */
	@Schema(description = "回执ID")
	private String bizId;

	/**
	 * 请求ID
	 */
	@Schema(description = "请求ID")
	private String requestId;

	public SysSmsRecords maskSensitive() {
		this.recipientPhone = SystemSensitiveMasking.maskPhoneNumber(this.recipientPhone);
		return this;
	}
}
