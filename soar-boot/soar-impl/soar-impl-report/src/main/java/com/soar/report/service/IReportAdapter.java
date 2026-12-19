package com.soar.report.service;

import com.soar.report.domain.ReportFile;

import java.io.OutputStream;
import java.util.List;
import java.util.Map;

public interface IReportAdapter {
    boolean isSupport(String showType);
    /**
     * 导出到pdf流
     *
     * @param os
     * @param reportFile
     * @param param
     * @return void
     * @author Tengyun Tech
     * @date 2024/1/18 15:14
     */
    void toPdf(OutputStream os, ReportFile reportFile, Map<String, Object> param, List<Object> dataList) throws Exception;

    /**
     * 导出到excel流
     *
     * @param os
     * @param reportFile
     * @param param
     * @param dataList
     * @return void
     * @author Tengyun Tech
     * @date 2024/1/20 13:12
     */
    void toExcel(OutputStream os, ReportFile reportFile, Map<String, Object> param, List<Object> dataList) throws Exception;

    /**
     * 导出为html
     *
    * @param os
    * @param reportFile
    * @param param
    * @param dataList
     * @return void
     * @author Tengyun Tech
     * @date 2025/1/16 10:14
     */
    void toHtml(OutputStream os, ReportFile reportFile, Map<String, Object> param, List<Object> dataList) throws Exception;

}
