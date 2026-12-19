package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统短信模板表 sys_sms_template
 * 
 * @author houzx
 * @date 2024/09/10 11:35
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统短信模板")
public class SysSmsTemplate extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 模板记录ID
	 */
	@Schema(description = "模板记录ID")
	private String templateId;
	/**
	 * 短信模板名称
	 */
	@Excel(name = "短信模板名称")
	@Schema(description = "短信模板名称")
	private String templateName;
	/**
	 * 短信模板编号
	 */
	@Excel(name = "短信模板编号")
	@Schema(description = "短信模板编号")
	private String templateSn;
	/**
	 * 模板内容
	 */
	@Excel(name = "模板内容")
	@Schema(description = "模板内容")
	private String content;
	/**
	 * 模板描述
	 */
	@Excel(name = "模板描述")
	@Schema(description = "模板描述")
	private String description;
	/**
	 * 模板状态
	 */
	@Excel(name = "模板状态")
	@Schema(description = "模板状态")
	private String status;

}
