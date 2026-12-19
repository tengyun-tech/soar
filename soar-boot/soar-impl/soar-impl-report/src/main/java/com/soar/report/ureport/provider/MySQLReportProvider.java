package com.soar.report.ureport.provider;


import com.bstek.ureport.provider.report.ReportProvider;
import com.soar.report.domain.ReportFile;
import com.soar.report.service.IReportService;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Setter
@Component
@ConfigurationProperties(prefix = "ureport.provider.mysql")
public class MySQLReportProvider implements ReportProvider {
    private static final String NAME = "MySQL数据库";
    private String prefix = "";
    private boolean disabled = false;

    @Autowired
    private IReportService reportService;

    /**
     * 根据报表名加载报表文件
     *
     * @param file 报表名称
     * @return 返回的InputStream
     */
    @Override
    public InputStream loadReport(String file) {
        ReportFile reportFile = reportService.selectByName(file);
        if (reportFile != null && reportFile.getContent() != null && reportFile.getContent().length > 0) {
            byte[] content = reportFile.getContent();
            return new ByteArrayInputStream(content);
        }
        return null;
    }

    /**
     * 根据报表名，删除指定的报表文件
     *
     * @param file 报表名称
     */
    @Override
    public void deleteReport(String file) {
        reportService.deleteByName(file);
    }

    /**
     * 获取所有的报表文件
     *
     * @return 返回报表文件列表
     */
    @Override
    public List<com.bstek.ureport.provider.report.ReportFile> getReportFiles() {
        try {
            ReportFile rpt = new ReportFile();
            rpt.setType("1");
            List<ReportFile> list = reportService.selectList(rpt);
            List<com.bstek.ureport.provider.report.ReportFile> reportList = new ArrayList<>();
            for (ReportFile reportFile : list) {
                reportList.add(new com.bstek.ureport.provider.report.ReportFile(getCorrectName(reportFile.getName()), reportFile.getUpdatedAt()));
            }
            return reportList;
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
        return null;
    }

    /**
     * 保存报表文件
     *
     * @param file    报表名称
     * @param content 报表的XML内容
     */
    @SneakyThrows
    @Override
    public void saveReport(String file, String content) {
        reportService.save(file, content);
    }

    /**
     * @return 返回存储器名称
     */
    @Override
    public String getName() {
        return NAME;
    }

    /**
     * @return 返回是否禁用
     */
    @Override
    public boolean disabled() {
        return disabled;
    }

    /**
     * @return 返回报表文件名前缀
     */
    @Override
    public String getPrefix() {
        return prefix;
    }

    /**
     * 获取没有前缀的文件名
     *
     * @param name 报表名称
     */

    private String getCorrectName(String name) {
        log.info("前缀:{}", prefix);
        if (name.startsWith(prefix)) {
            name = name.substring(prefix.length());
        }
        return name;
    }
}