package com.soar.common.model;


import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * model基类
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@Schema(description = "model基类")
public class BaseModel<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * Id
     */
    @Schema(description = "主键")
    private T id;
    /**
     * 创建者
     */
    //@Excel(name = "创建者")
    @Schema(description = "创建者")
    private Long createdBy;
    /**
     * 创建者名称
     */
    @Schema(description = "创建者名称")
    private String createByName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "调用时间")
    private Date createdAt;

    /**
     * 更新者
     */
    @Schema(description = "更新者")
    private Long updatedBy;
    /**
     * 更新者名称
     */
    @Schema(description = "更新者名称")
    private String updateByName;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private Date updatedAt;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
}
