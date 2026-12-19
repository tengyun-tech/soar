package com.soar.report.service.impl;

import com.soar.auth.utils.SecurityUtil;
import com.soar.report.domain.ReportFile;
import com.soar.report.jreport.JasperReportAdapterImpl;
import com.soar.report.mapper.ReportFileMapper;
import com.soar.report.service.IReportAdapter;
import com.soar.report.service.IReportService;
import com.soar.report.ureport.UReportAdapterImpl;
import com.soar.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService implements IReportService {
    private final ReportFileMapper reportFileMapper;
    private final Map<String, IReportAdapter> adapterMap;
    private final String reportTypeErrMsg = "报表类型不正确，允许的类型：1-ureport, 2-jasperReport";


    public ReportService(UReportAdapterImpl uReportAdapter, JasperReportAdapterImpl jasperReportAdapter, ReportFileMapper reportFileMapper) {
        this.reportFileMapper = reportFileMapper;
        adapterMap = new HashMap<>();
        adapterMap.put("1", uReportAdapter);
        adapterMap.put("2", jasperReportAdapter);
    }

    @Override
    public void preview(HttpServletRequest request, HttpServletResponse response, String code) throws Exception {
        ReportFile reportFile = reportFileMapper.selectByCode(code);
        if (reportFile == null) {
            String msg = "报表(" + code + ")不存在";
            response.getOutputStream().write(msg.getBytes(StandardCharsets.UTF_8));
            return;
        }
        IReportAdapter adapter = adapterMap.get(reportFile.getType());
        if (adapter == null) {
            response.getOutputStream().write(reportTypeErrMsg.getBytes(StandardCharsets.UTF_8));
            return;
        }
        if (ReportFile.SHOW_TYPE_HTML.equals(reportFile.getShowType()) && adapter.isSupport(ReportFile.SHOW_TYPE_HTML)) {
            response.setContentType("text/html; charset=UTF-8");
            adapter.toHtml(response.getOutputStream(), reportFile, null, null);
        } else if (ReportFile.SHOW_TYPE_EXCEL.equals(reportFile.getShowType()) && adapter.isSupport(ReportFile.SHOW_TYPE_EXCEL)) {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("content-Disposition", "attachment; filename=" + code + ".xls");
            adapter.toExcel(response.getOutputStream(), reportFile, null, null);
        } else {
            //默认位pdf
            response.setContentType("application/pdf");
            response.setHeader("content-Disposition", "inline; filename=" + code + ".pdf");
            adapter.toPdf(response.getOutputStream(), reportFile, null, null);
        }
    }

    @Override
    public void export(HttpServletResponse response, String code, String type) throws Exception {
        ReportFile reportFile = reportFileMapper.selectByCode(code);
        if (reportFile == null) {
            String msg = "报表(" + code + ")不存在";
            response.getOutputStream().write(msg.getBytes(StandardCharsets.UTF_8));
            return;
        }
        response.setContentType("application/vnd.ms-excel");
        response.setHeader("content-Disposition", "attachment;fileName=" + URLEncoder.encode(code + ".xlsx", StandardCharsets.UTF_8));

        IReportAdapter adapter = adapterMap.get(reportFile.getType());
        if (adapter == null) {
            response.getOutputStream().write(reportTypeErrMsg.getBytes(StandardCharsets.UTF_8));
            return;
        }
        adapter.toExcel(response.getOutputStream(), reportFile, null, null);
    }

    public ReportFile selectByName(String name) {
        return reportFileMapper.selectByName(name);
    }

    public boolean deleteByName(String name) {
        return reportFileMapper.deleteByName(name) > 0;
    }

    public List<ReportFile> selectList(ReportFile reportFile) {
        return reportFileMapper.selectList(reportFile);
    }

    public void save(String file, String content) {
        if(StringUtils.isEmpty(content)){
            content = null;
        }
        ReportFile reportFile = reportFileMapper.selectByName(file);
        if (reportFile == null) {
            String simpleName = file;
            if (file.contains(":")) {
                simpleName = simpleName.substring(file.indexOf(":") + 1);
            }
            if (file.contains(".")) {
                simpleName = simpleName.substring(0, file.indexOf("."));
            }
            reportFile = new ReportFile();
            reportFile.setCode(simpleName);
            reportFile.setName(file);
            if(content!=null) {
                reportFile.setContent(content.getBytes(StandardCharsets.UTF_8));
            }
            reportFile.setType("1");
            reportFile.setShowType("html");
            reportFile.setRemark(simpleName);
            reportFile.setCreatedBy(SecurityUtil.getUserId());
            reportFile.setCreatedAt(new Date());
            reportFile.setUpdatedBy(SecurityUtil.getUserId());
            reportFile.setUpdatedAt(new Date());
            reportFileMapper.insert(reportFile);
        } else {
            if(content!=null) {
                reportFile.setContent(content.getBytes(StandardCharsets.UTF_8));
            }
            reportFileMapper.updateById(reportFile);
        }
    }
}
