package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统意见建议表 sys_idea
 * 
 * @author apple
 * @date 2023/07/23 15:27
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统意见建议表 sys_idea")
public class SysIdea extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;

    /**
     * 类型,1-功能建议,2-BUG反馈,3-业务咨询
     */
	@Schema(description = "类型,1-功能建议,2-BUG反馈,3-业务咨询")
	private String type;
	/**
	 * 内容
	 */
	@Schema(description = "内容")
	private String content;
	/**
	 * 联系方式
	 */
	@Schema(description = "联系方式")
	private String contact;
	/**
	 * 图片地址
	 */
	@Schema(description = "图片地址")
	private String img;
	/**
	 * 状态,0-未回复,1-已回复
	 */
	@Schema(description = "状态,0-未回复,1-已回复")
	private Integer status;
}
