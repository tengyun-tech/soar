package com.soar.report.jreport;

import com.soar.core.utils.file.FileUtils;
import com.soar.report.domain.ReportFile;
import com.soar.report.service.impl.ReportAdapter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.export.*;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.*;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service("jasperReportAdapter")
@Slf4j
public class JasperReportAdapterImpl extends ReportAdapter {
    @Resource
    private DataSource dataSource;

    private final static String[] SUPPORTS = new String[]{"pdf", "excel"};

    @Override
    public String[] getSupports() {
        return SUPPORTS;
    }

    /**
     * 导出到流
     *
     * @param os
     * @param reportFile
     * @param param
     * @return void
     * @author Tengyun Tech
     * @date 2024/1/18 15:14
     */
    public void toPdf(OutputStream os, ReportFile reportFile, Map<String, Object> param, List<Object> dataList) throws IOException, JRException, SQLException {
        JasperPrint jasperPrint;
        JRDataSource ds;
        JasperReport jasperReport = loadReport(reportFile);
        if (dataList != null && dataList.size() > 0) {
            ds = new JRBeanCollectionDataSource(dataList);
            jasperPrint = JasperFillManager.fillReport(jasperReport, param, ds);
        } else {
            jasperPrint = JasperFillManager.fillReport(jasperReport, param, dataSource.getConnection());
        }
        // 写入pdf数据
        JasperExportManager.exportReportToPdfStream(jasperPrint, os);
        os.flush();
    }

    @Override
    public void toExcel(OutputStream os, ReportFile reportFile, Map<String, Object> param, List<Object> dataList) throws Exception {
        JasperPrint jasperPrint;
        JRDataSource ds;
        JasperReport jasperReport = loadReport(reportFile);
        if (dataList != null && dataList.size() > 0) {
            ds = new JRBeanCollectionDataSource(dataList);
            jasperPrint = JasperFillManager.fillReport(jasperReport, param, ds);
        } else {
            jasperPrint = JasperFillManager.fillReport(jasperReport, param, dataSource.getConnection());
        }

        //设置导出时参数
        SimpleXlsxReportConfiguration conf = new SimpleXlsxReportConfiguration();
        conf.setWhitePageBackground(false);
        conf.setDetectCellType(true);

        JRXlsxExporter exporter = new JRXlsxExporter();
        exporter.setConfiguration(conf);

        //设置输入项
        ExporterInput exporterInput = new SimpleExporterInput(jasperPrint);
        exporter.setExporterInput(exporterInput);

        //设置输出项
        OutputStreamExporterOutput exporterOutput = new SimpleOutputStreamExporterOutput(os);
        exporter.setExporterOutput(exporterOutput);

        exporter.exportReport();
        os.flush();
    }

    private JasperReport loadReport(ReportFile reportFile) throws JRException {
        JasperReport jasperReport;
        InputStream reportBody = new ByteArrayInputStream(reportFile.getContent());
        byte[] bytes = Arrays.copyOf(reportFile.getContent(), 5);
        if ("<?xml".equals(new String(bytes))) {
            //判断类型，如果是jrxml，需要编译
            jasperReport = JasperCompileManager.compileReport(reportBody);
        } else {
            jasperReport = (JasperReport) JRLoader.loadObject(reportBody);
        }
        return jasperReport;
    }

    @Override
    public void toHtml(OutputStream os, ReportFile reportFile, Map<String, Object> param, List<Object> dataList) throws Exception {
        JasperPrint jasperPrint;
        JRDataSource ds;
        JasperReport jasperReport = loadReport(reportFile);
        if (dataList != null && dataList.size() > 0) {
            ds = new JRBeanCollectionDataSource(dataList);
            jasperPrint = JasperFillManager.fillReport(jasperReport, param, ds);
        } else {
            jasperPrint = JasperFillManager.fillReport(jasperReport, param, dataSource.getConnection());
        }
        File file = new File("./tmp/" + reportFile.getCode() + ".html");
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
            log.debug("临时保存路径：" + file.getAbsolutePath());
        }
        // 写入html数据
        JasperExportManager.exportReportToHtmlFile(jasperPrint, file.getAbsolutePath());
        if (file.exists()) {
            // 将html写入输出流
            FileInputStream fis = new FileInputStream(file);
            os.write(fis.readAllBytes());
            os.flush();
            fis.close();
            FileUtils.delete(file);
        } else {
            log.error("报表编号：" + reportFile.getCode()+"，导出html文件失败");
        }
    }
}
