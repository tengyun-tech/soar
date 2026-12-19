package com.soar.report.controller;

import com.soar.report.service.IReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 报表操作
 *
 * @author Tengyun Tech
 * @date 2024/1/19 22:17
 */
@RestController
@RequestMapping("/report")
@Tag(name = "报表操作")
public class ReportController {
    private final IReportService iReportService;

    public ReportController(IReportService iReportService) {
        this.iReportService = iReportService;
    }

    /**
     * 在线打开报表
     *
     * @param code
     * @return void
     * @author Tengyun Tech
     * @date 2024/1/19 00:14
     */
    @GetMapping("preview/{code}")
    @Operation(summary = "在线打开报表", parameters = {
            @Parameter(name = "code", description = "报表代码")
    })
    public void preview(HttpServletRequest request, HttpServletResponse response,
                        @PathVariable("code") String code) throws Exception {
        iReportService.preview(request, response, code);
    }

    /**
     * 导出
     *
     * @param response
     * @param code
     * @param type
     * @return void
     * @author Tengyun Tech
     * @date 2024/1/20 16:17
     */
    @GetMapping("export/{code}")
    @Operation(summary = "导出", parameters = {
            @Parameter(name = "code", description = "报表代码"),
            @Parameter(name = "type", description = "导出文件类型，pdf,excel")
    })
    public void export(HttpServletResponse response,
                       @PathVariable("code") String code,
                       String type) throws Exception {
        iReportService.export(response, code, type);
    }
}
