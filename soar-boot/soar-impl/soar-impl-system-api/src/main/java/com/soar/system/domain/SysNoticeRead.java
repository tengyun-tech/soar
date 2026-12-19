package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知公告已读表 sys_notice_read
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "通知公告已读表 sys_notice_read")
public class SysNoticeRead extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 关联用户编号
	 */
    @Schema(description = "关联用户ID")
	private Long userId;
	/**
	 * 关联通知公告ID
	 */
    @Schema(description = "关联通知公告ID")
	private Long notice;
	/**
	 * 阅读时长
	 */
    @Schema(description = "阅读时长")
	private Long readSeconds;

}
