package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统消息文件表 sys_notice_file
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统消息文件表 sys_notice_file")
public class SysNoticeFile extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 通知id
	 */
    @Schema(description = "通知id")
	private Long notice;
	/**
	 * 文件标题(原文件名)
	 */
	private String title;

	/**
	* 文件名称(系统标准化的文件名，用于存储)
	*/
	private String name;

	/**
	* 是否删除
	*/
	@Schema(description = "是否删除")
	private int delFlag;

}
