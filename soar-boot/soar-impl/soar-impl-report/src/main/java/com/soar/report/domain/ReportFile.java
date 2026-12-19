package com.soar.report.domain;


import com.soar.common.model.BaseModel;
import com.soar.common.model.UploadFile;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 报表表 rpt_ureport_file
 *
 * @author teyu
 * @date 2022-07-22
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "报表表 rpt_ureport_file")
public class ReportFile extends BaseModel<Long> {
    @Serial
    private static final long serialVersionUID = 1L;
    public static final String SHOW_TYPE_HTML = "html";
    public static final String SHOW_TYPE_PDF = "pdf";
    public static final String SHOW_TYPE_EXCEL = "excel";
    public static final String TYPE_UREPORT = "1";
    public static final String TYPE_JASPERREPORT = "2";


    /**
     * 编码
     */
    private String code;

    /**
     * 报表名称
     */
    @Schema(description = "报表名称")
    private String name;
    /**
     * 类型,1-ureport,2-jasperReport
     */
    private String type;
    /**
     * 报表内容
     */
    @Schema(description = "报表内容")
    private byte[] content;

    @Schema(description = "报表文件")
    private UploadFile reportFile;
    /**
     * 菜单ID
     */
    @Schema(description = "菜单ID")
    private String menuId;
    /**
     * 报表显示方式
     */
    @Schema(description = "报表显示方式")
    private String showType;

}
