package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.List;

/**
 * 字典分类表 sys_dict
 * 
 * @author admin
 * @date 2026/03/28 09:52
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "字典分类")
public class SysDict extends BaseModel<Long> {
	@Serial
	private static final long serialVersionUID = 1L;
	
	/**
	 * 字典编码
	 */
	@Excel(name = "字典编码")
	@Schema(description = "字典编码")
	private String dictCode;
	/**
	 * 字典名称
	 */
	@Excel(name = "字典名称")
	@Schema(description = "字典名称")
	private String dictName;
	/**
	 * 状态
	 */
	@Excel(name = "状态")
	@Schema(description = "状态")
	private Integer status;

	private List<SysDictItem> items;
}
