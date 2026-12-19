package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统文件表 sys_disk_file
 * 
 * @author Tengyun Tech
 * @date 2023/05/27 16:43
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统文件表 sys_disk_file")
public class SysDiskFile extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;

    /**
    * disk-网络硬盘
    */
	public static String CATE_DISK = "disk";
	/**
	* 资源
	*/
	public static String CATE_RES = "res";
	/**
	* tmp-临时
	*/
	public static String CATE_TMP = "tmp";
	
	/**
	 * 所属目录ID
	 */
    @Schema(description = "所属目录ID")
	private Long folder;
	/**
	 * 文件分组, disk-网络硬盘,tmp-临时
	 */
    @Schema(description = "文件分组, disk-网络硬盘,tmp-临时")
	private String cate;
	/**
	 * 文件标题(原文件名)
	 */
    @Schema(description = "文件标题(原文件名)")
	private String title;
	/**
	 * 文件名称(系统标准化的文件名，用于存储)
	 */
    @Schema(description = "文件名称(系统标准化的文件名，用于存储)")
	private String fileName;
	/**
	 * 文件大小
	 */
    @Schema(description = "文件大小")
	private Long length;
	/**
	 * 文件类型
	 */
    @Schema(description = "文件类型")
	private String suffix;
	/**
	 * 文件保存地址
	 */
    @Schema(description = "文件保存地址")
	private String url;
	/**
	 * 业务类型
	 */
    @Schema(description = "业务类型")
	private String bizType;
	/**
	 * 业务ID
	 */
    @Schema(description = "业务ID")
	private Long bizId;

}
