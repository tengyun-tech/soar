package com.soar.report.ureport;

import com.bstek.ureport.export.ExportConfigureImpl;
import com.bstek.ureport.export.ExportManager;
import com.bstek.ureport.export.html.HtmlReport;
import com.soar.report.domain.ReportFile;
import com.soar.report.service.impl.ReportAdapter;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Service("uReportAdapter")
public class UReportAdapterImpl extends ReportAdapter {
    private final ExportManager exportManager;
    private final static String[] SUPPORTS = new String[]{"pdf","excel", "html"};

    public UReportAdapterImpl(ExportManager exportManager) {
        this.exportManager = exportManager;
    }

    @Override
    public String[] getSupports() {
        return SUPPORTS;
    }

    @Override
    public void toPdf(OutputStream os, ReportFile reportFile, Map<String, Object> param, List<Object> dataList) throws Exception {
        try {
            ExportConfigureImpl exportConfigure = new ExportConfigureImpl(reportFile.getName(), param, os);
            exportManager.exportPdf(exportConfigure);
            os.flush();
        } catch (Exception e) {
            throw new Exception("exportPdf error", e);
        }
    }

    @Override
    public void toExcel(OutputStream os, ReportFile reportFile, Map<String, Object> param, List<Object> dataList) throws Exception {
        try {
            ExportConfigureImpl exportConfigure = new ExportConfigureImpl(reportFile.getName(), param, os);
            exportManager.exportExcel(exportConfigure);
            os.flush();
        } catch (Exception e) {
            throw new Exception("exportPdf error", e);
        }
    }

    @Override
    public void toHtml(OutputStream os, ReportFile reportFile, Map<String, Object> param, List<Object> dataList) throws Exception {
        try {
            HtmlReport htmlReport = exportManager.exportHtml(reportFile.getName(), "/", param);
            String style = htmlReport.getStyle();
            String body = htmlReport.getContent();
            style = "<head> <meta charset=\"UTF-8\"><style ref='stylesheet'>" + style + "</style></head>";
            body = "<body>" + body +"</body>";
            os.write(style.getBytes(StandardCharsets.UTF_8));
            os.write(body.getBytes(StandardCharsets.UTF_8));
            os.flush();
        } catch (Exception e) {
            throw new Exception("exportHtml error", e);
        }
    }
}
