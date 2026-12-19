package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统文件目录表 sys_disk_folder
 * 
 * @author apple
 * @date 2023/05/27 16:43
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统文件目录表 sys_disk_folder")
public class SysDiskFolder extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;

    /**
     * 上级目录
     */
    @Schema(description = "上级目录")
	private Long pid;
	/**
	 * 目录名称
	 */
    @Schema(description = "目录名称")
	private String name;

}
