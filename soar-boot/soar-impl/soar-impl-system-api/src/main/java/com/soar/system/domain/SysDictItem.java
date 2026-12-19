package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 字典明细表 sys_dict_item
 * 
 * @author admin
 * @date 2026/03/28 09:52
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "字典明细")
public class SysDictItem extends BaseModel<Long> {
	@Serial
	private static final long serialVersionUID = 1L;
	
	/**
	 * 字典ID
	 */
	@Excel(name = "字典ID")
	@Schema(description = "字典ID")
	private Long dictId;
	/**
	 * 编码
	 */
	@Excel(name = "编码")
	@Schema(description = "编码")
	private String itemCode;
	/**
	 * 名称
	 */
	@Excel(name = "名称")
	@Schema(description = "名称")
	private String itemName;
	/**
	 * 上级ID
	 */
	@Excel(name = "上级ID")
	@Schema(description = "上级ID")
	private Long parentId;
	/**
	 * 上级名称
	 */
	@Excel(name = "上级名称")
	@Schema(description = "上级名称")
	private String parentName;
	/**
	 * 排序
	 */
	@Excel(name = "排序")
	@Schema(description = "排序")
	private Integer sortNo;
	/**
	 * 状态
	 */
	@Excel(name = "状态")
	@Schema(description = "状态")
	private Integer status;

}
