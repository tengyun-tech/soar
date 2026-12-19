package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 系统机构表 sys_org
 * 
 * @author admin
 * @date 2026/03/28 09:52
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统机构")
public class SysOrg extends BaseModel<Long> {
	@Serial
	private static final long serialVersionUID = 1L;
	
	/**
	 * 机构编码
	 */
	@Excel(name = "机构编码")
	@Schema(description = "机构编码")
	private String orgCode;
	/**
	 * 机构名称
	 */
	@Excel(name = "机构名称")
	@Schema(description = "机构名称")
	private String orgName;
	/**
	 * 上级机构
	 */
	@Excel(name = "上级机构")
	@Schema(description = "上级机构")
	private Long parentId;
	/**
	 * 上级机构名称
	 */
	@Excel(name = "上级机构名称")
	@Schema(description = "上级机构名称")
	private String parentName;
	/**
	 * 层级，从1开始
	 */
	@Excel(name = "层级，从1开始")
	@Schema(description = "层级，从1开始")
	private Integer level;
	/**
	 * 启用/禁用
	 */
	@Excel(name = "启用/禁用")
	@Schema(description = "启用/禁用")
	private Integer status;

}
