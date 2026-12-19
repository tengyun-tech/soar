package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统意见建议回复表 sys_idea_reply
 * 
 * @author apple
 * @date 2023/07/23 16:55
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统意见建议回复表 sys_idea_reply")
public class SysIdeaReply extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 意见ID
	 */
    @Schema(description = "意见ID")
	private Long idea;
	/**
	 * 回复内容
	 */
    @Schema(description = "回复内容")
	private String content;
	/**
	 * 回复对象
	 */
    @Schema(description = "回复对象")
	private Long replyTo;
	/**
	 * 点赞数量
	 */
    @Schema(description = "点赞数量")
	private Integer praise;

}
