package com.soar.system.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 待办事项表 schedule
 * 
 * @author admin
 * @date 2024/06/05 16:21
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "待办事项")
public class SysSchedule extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;
	
    /**
     * 标题
     */
	@Schema(description = "标题")
	private String title;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String content;
	/**
	 * 完成状态
	 */
	@Schema(description = "完成状态")
	private String state;
	/**
	 * URL
	 */
	@Schema(description = "URL")
	private String url;
	/**
	 * 优先级
	 */
	@Schema(description = "优先级")
	private String priority;
	/**
	 * 开始日期
	 */
	@JsonFormat(pattern = "yyyy-MM-dd")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Schema(description = "开始日期")
	private Date startDate;
	/**
	 * 截止日期
	 */
	@JsonFormat(pattern = "yyyy-MM-dd")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Schema(description = "截止日期")
	private Date endDate;

	/**
	 * 完成时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Schema(description = "完成时间")
	private Date finishTime;
}
