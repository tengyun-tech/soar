package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统通知接收人表 sys_notice_recv
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统通知接收人表 sys_notice_recv")
public class SysNoticeRecv extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 通知ID
	 */
    @Schema(description = "通知ID")
	private Long notice;
	/**
	 * 用户编号
	 */
    @Schema(description = "用户ID")
	private Long userId;

	/**
	* 用户姓名，关联用户表获取
	*/
	private String userName;

}
