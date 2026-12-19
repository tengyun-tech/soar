package com.soar.common.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 项目基本信息
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@Schema(description = "项目基本信息")
public class ProjectInfo {
    /**
     * 系统版本号
     */
    @Schema(description = "系统版本号")
    private String version = "0.0.1";

    /**
     * 项目名称
     */
    @Schema(description = "项目名称")
    private String name = "soar";

    /**
     * 系统简称
     */
    @Schema(description = "系统简称")
    private String shortName = "soar";

    /**
     * 版权年份
     */
    @Schema(description = "版权年份")
    private String copyrightYear = "2020";
    /**
     * 版权所属公司
     */
    @Schema(description = "版权所属公司")
    private String copyrightCompany = "soar";
    /**
     * 网站备案信息
     */
    @Schema(description = "网站备案信息")
    private String icp = "";
    /**
     * 是否显示ICP
     */
    @Schema(description = "是否显示ICP")
    private boolean showIcp;
    /**
     * 联系电话
     */
    @Schema(description = "联系电话")
    private String contactPhone = "";
    /**
     * 联系人
     */
    @Schema(description = "联系人")
    private String contactName = "";
}
