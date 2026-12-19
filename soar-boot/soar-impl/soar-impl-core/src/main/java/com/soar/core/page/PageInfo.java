package com.soar.core.page;

import com.soar.util.StringUtils;

/**
 * 分页数据
 *
 * @author apple
 * @date 2022/03/23
 */
public class PageInfo {
    /**
     * 当前记录起始索引
     */
    private Integer pageNum;

    /**
     * 每页显示记录数
     */
    private Integer pageSize;

    /**
     * 排序列
     */
    private String orderByColumn;
    /**
     * 排序的方向 "desc" 或者 "asc".
     */

    private String isAsc;
    /**
     * 数据库中字段是否驼峰命令风格
     */
    private boolean isCamelStyle;
    /**
     * 导出数据的页码，0-表示全部，从1开始
     */
    private String exportPageNum;

    public String getOrderBy() {
        if (StringUtils.isEmpty(orderByColumn)) {
            return "";
        }
        String column = orderByColumn;
        if (!isCamelStyle) {
            //将字段转换为下划线模式
            column = StringUtils.toUnderScoreCase(orderByColumn);
        }
        return column + " " + ((StringUtils.isEmpty(isAsc)) ? "asc" : isAsc);
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getOrderByColumn() {
        return orderByColumn;
    }

    public void setOrderByColumn(String orderByColumn) {
        this.orderByColumn = orderByColumn;
    }

    public String getIsAsc() {
        return isAsc;
    }

    public void setIsAsc(String isAsc) {
        this.isAsc = isAsc;
    }

    public boolean isCamelStyle() {
        return isCamelStyle;
    }

    public void setCamelStyle(boolean camelStyle) {
        isCamelStyle = camelStyle;
    }

    public String getExportPageNum() {
        return exportPageNum;
    }

    public void setExportPageNum(String exportPageNum) {
        this.exportPageNum = exportPageNum;
    }
}
