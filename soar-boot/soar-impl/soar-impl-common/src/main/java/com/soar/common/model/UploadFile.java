package com.soar.common.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "上传文件")
public class UploadFile {
    /**
     * 原文件名
     */
    @Schema(description = "原文件名")
    private String title;
    /**
     * 文件长传后带路径文件名
     */
    @Schema(description = "文件长传后带路径文件名")
    private String name;
}
