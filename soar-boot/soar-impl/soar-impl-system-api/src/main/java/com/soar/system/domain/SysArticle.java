package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;

/**
 * 文章发布表 sys_article
 * 
 * @author apple
 * @date 2023/07/23 10:42
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
@Schema(description = "文章发布表 sys_article")
public class SysArticle extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;

    /**
     * 主题编号
     */
    @Schema(description = "主题编号")
	private String topic;
	/**
	 * 上级目录
	 */
    @Schema(description = "上级目录")
	private Long pid;
	/**
	 * 主题文字
	 */
    @Schema(description = "主题文字")
	private String topicTitle;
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
	 * 内容
	 */
    @Schema(description = "内容")
	private String content;

	private List<SysArticle> children;

	public void addChild(SysArticle article){
		if(children==null){
			children = new ArrayList<>();
		}
		children.add(article);
	}

	public void fix(){
        try {
            this.content = URLDecoder.decode(this.content, "utf-8");
        }catch (Exception e){
            log.warn("解码文章内容失败: id={}", this.getId(), e);
        }
		this.topic = this.topic.trim();
		this.topicTitle = this.topicTitle.trim();
	}
}
