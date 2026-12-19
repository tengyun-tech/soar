package com.soar.core.page;

import com.soar.common.constants.Constants;
import com.soar.util.servlet.ServletUtils;

/**
 * 表格数据处理
 *
 * @author apple
 * @date 2022/03/23
 */
public class PapeHelper {
    /**
     * 封装分页对象
     */
    public static PageInfo getPageDomain() {
        PageInfo pageInfo = new PageInfo();
        pageInfo.setPageNum(ServletUtils.getParameterToInt(Constants.PAGE_NUM));
        pageInfo.setPageSize(ServletUtils.getParameterToInt(Constants.PAGE_SIZE));
        pageInfo.setOrderByColumn(ServletUtils.getParameter(Constants.ORDER_BY_COLUMN));
        pageInfo.setCamelStyle("true".equalsIgnoreCase(ServletUtils.getParameter(Constants.IS_CAMEL_STYLE)));
        pageInfo.setIsAsc(ServletUtils.getParameter(Constants.IS_ASC));
        pageInfo.setExportPageNum(ServletUtils.getParameter(Constants.EXPORT_PAGE_NUM));
        return pageInfo;
    }

    public static PageInfo buildPageRequest() {
        return getPageDomain();
    }
}
