package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统短信模板参数表 sys_sms_template_params
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统短信模板参数")
public class SysSmsTemplateParams extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 模板参数ID
	 */
	@Schema(description = "模板参数ID")
	private String templateParamId;
	/**
	 * 模板记录ID
	 */
	@Schema(description = "模板记录ID")
	private String templateId;
	/**
	 * 参数名称
	 */
	@Excel(name = "参数名称")
	@Schema(description = "参数名称")
	private String paramName;
	/**
	 * 参数类型
	 */
	@Excel(name = "参数类型")
	@Schema(description = "参数类型")
	private String paramType;
	/**
	 * 参数描述
	 */
	@Excel(name = "参数描述")
	@Schema(description = "参数描述")
	private String description;

}
