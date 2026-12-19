package com.soar.common.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 树组件对应结构体
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ToString
@Schema(description = "树组件对应结构体")
public class TreeData implements Comparable<TreeData>, Serializable {
    /**
     * id
     */
    @Schema(description = "id")
    private Long id;
    /**
     * 上级
     */
    @Schema(description = "上级")
    private String parent;
    /**
     * 名称
     */
    @Schema(description = "名称")
    private String label;

    @Schema(description = "值")
    private String value;
    /**
     * 编码
     */
    @Schema(description = "编码")
    private String code;
    /**
     * 显示顺序
     */
    @Schema(description = "显示顺序")
    private Integer orderNum;
    /**
     * 子节点
     */
    @Schema(description = "子节点")
    private List<TreeData> children;
    private Object data;

    @Override
    public int compareTo(TreeData o) {
        if (this.getOrderNum() == null || o == null || o.getOrderNum() == null) {
            return 0;
        }
        return this.getOrderNum() - o.getOrderNum();
    }

    public void addChild(TreeData item) {
        if (children == null) {
            children = new ArrayList<>();
        }
        children.add(item);
    }
}
