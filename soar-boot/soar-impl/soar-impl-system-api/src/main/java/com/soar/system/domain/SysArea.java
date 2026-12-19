package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 地区表 sys_area
 * 
 * @author admin
 * @date 2025/01/12 20:27
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "地区")
public class SysArea extends BaseModel<Integer> {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 地区编码
	 */
	@Excel(name = "地区编码")
	@Schema(description = "地区编码")
	private Integer code;
	/**
	 * 地区名称
	 */
	@Excel(name = "地区名称")
	@Schema(description = "地区名称")
	private String name;
	/**
	 * 地区等级 分省市区
	 */
	@Excel(name = "地区等级 分省市区")
	@Schema(description = "地区等级 分省市区")
	private Integer level;
	/**
	 * 祖籍ID列表
	 */
	@Excel(name = "祖籍ID列表")
	@Schema(description = "祖籍ID列表")
	private String ancestors;
	/**
	 * 祖籍名列表
	 */
	@Excel(name = "祖籍名列表")
	@Schema(description = "祖籍名列表")
	private String ancestorsName;
	/**
	 * 父id
	 */
	@Excel(name = "父id")
	@Schema(description = "父id")
	private Integer parentId;

}
