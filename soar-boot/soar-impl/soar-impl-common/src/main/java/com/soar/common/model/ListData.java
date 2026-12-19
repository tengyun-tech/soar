package com.soar.common.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 表格分页数据对象
 *
 * @author apple
 * @date 2022/03/23
 */
@Schema(description = "表格分页数据对象")
@Data
@Accessors(chain = true)
public class ListData implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 总记录数
     */
    @Schema(description = "总记录数")
    private long total;
    /**
     * 列表数据
     */
    @Schema(description = "列表数据")
    private List<?> rows;
    public ListData(){

    }
    /**
     * 分页
     *
     * @param list  列表数据
     * @param total 总记录数
     */
    public ListData(List<?> list, int total) {
        this.rows = list;
        this.total = total;
    }
}
