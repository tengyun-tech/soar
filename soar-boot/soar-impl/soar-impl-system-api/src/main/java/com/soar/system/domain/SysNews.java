package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.net.URLDecoder;

/**
 * 系统新闻表 sys_news
 * 
 * @author apple
 * @date 2023/05/27 16:44
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
@Schema(description = "系统新闻表 sys_news")
public class SysNews extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;

    /**
     * 封面
     */
    @Schema(description = "封面")
	private String cover;
	/**
	 * 标题
	 */
    @Schema(description = "标题")
	private String title;
	/**
	 * 内容简介
	 */
    @Schema(description = "内容简介")
	private String description;
	/**
	 * 内容
	 */
    @Schema(description = "内容")
	private String content;
	/**
	 * 阅读量
	 */
    @Schema(description = "阅读量")
	private Long viewCnt;
	/**
	 * 作者
	 */
    @Schema(description = "作者")
	private String author;

	private String coverUrl;

	public void viewCntInc() {
		if (this.viewCnt == null) {
			this.viewCnt = 0L;
		}
		this.viewCnt += 1;
	}

	public void fix(){
        try {
            this.content = URLDecoder.decode(this.content, "utf-8");
        }catch (Exception e){
            log.warn("解码新闻内容失败: id={}", this.getId(), e);
        }
    }

}
