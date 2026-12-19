package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.net.URLDecoder;
import java.util.List;

/**
 * 通知公告表 sys_notice
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
@Schema(description = "通知公告表 sys_notice")
public class SysNotice extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;

    /**
    * 公告
    */
	public static int TYPE_1 = 1;
	/**
	* 提醒
	*/
	public static int TYPE_2 = 2;
	/**
	* 私信
	*/
	public static int TYPE_3 = 3;

	
	/**
	 * 封面
	 */
    @Schema(description = "封面")
	private String cover;
	/**
	 * 类型
	 */
    @Schema(description = "类型")
	private Integer type;
	/**
	 * 标题
	 */
    @Schema(description = "标题")
	private String title;
	/**
	 * 简介
	 */
    @Schema(description = "简介")
	private String description;
	/**
	 * 内容
	 */
    @Schema(description = "内容")
	private String content;
	/**
	 * 附件数量
	 */
    @Schema(description = "附件数量")
	private Long fileCnt;
	/**
	 * 阅读量
	 */
    @Schema(description = "阅读量")
	private Long readCnt;

	/**
	* 作者
	*/
	private String author;

	/**
	* 接收人，只用于跟前端交互
	*/
	private List<SysNoticeRecv> recvs;

	/**
	* 阅读记录ID
	*/
	private Long readId;

	private List<SysNoticeFile> fileList;

    public SysNotice readInc() {
		if(this.readCnt==null){
			this.readCnt = 0L;
		}
		this.readCnt++;
		return this;
    }

	public void fix(){
        try {
            this.content = URLDecoder.decode(this.content, "utf-8");
        }catch (Exception e){
            log.warn("解码通知内容失败: id={}", this.getId(), e);
        }
    }
}
