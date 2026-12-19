package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统消息表 sys_msg
 * 
 * @author admin
 * @date 2024/08/01 11:57
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统消息")
public class SysMsg extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;
	public static final Long GROUP_DOWNLOAD = 1L;
	public static final Long GROUP_SYSTEM = 2L;
	public static final String TYPE_TEXT = "1";
	public static final String TYPE_FILE = "2";
	/**
	 * 消息ID
	 */
	@Excel(name = "消息ID")
	@Schema(description = "消息ID")
	private String msgId;
	/**
	 * 消息分组
	 */
	@Excel(name = "消息分组")
	@Schema(description = "消息分组")
	private Long groupId;
	/**
	 * 消息类型
	 */
	@Excel(name = "消息类型")
	@Schema(description = "消息类型")
	private String type;
	/**
	 * 发送人
	 */
	@Excel(name = "发送人")
	@Schema(description = "发送人")
	private Long sender;
	/**
	 * 接收人
	 */
	@Excel(name = "接收人")
	@Schema(description = "接收人")
	private Long receiver;
	/**
	 * 内容
	 */
	@Excel(name = "内容")
	@Schema(description = "内容")
	private String content;
	/**
	 * 回复对象
	 */
	@Excel(name = "回复对象")
	@Schema(description = "回复对象")
	private Long replyTo;
	/**
	 * @对象
	 */
	@Excel(name = "@对象")
	@Schema(description = "@对象")
	private Long atUser;
	/**
	 * 已读标志
	 */
	@Excel(name = "已读标志")
	@Schema(description = "已读标志")
	private Long readed;
	/**
	 * 发送人姓名
	 */
	@Excel(name = "发送人姓名")
	@Schema(description = "发送人姓名")
	private String senderName;
	/**
	 * 接收人姓名
	 */
	@Excel(name = "接收人姓名")
	@Schema(description = "接收人姓名")
	private String receiverName;

    public void incReaded() {
		if(readed==null){
			readed = 0L;
		}
		readed++;
    }
}
