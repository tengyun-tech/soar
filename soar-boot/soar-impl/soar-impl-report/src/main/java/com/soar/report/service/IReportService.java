package com.soar.report.service;

import com.soar.report.domain.ReportFile;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public interface IReportService {
    void preview(HttpServletRequest request, HttpServletResponse response, String code) throws Exception;

    void export(HttpServletResponse response, String code, String type) throws Exception;

    ReportFile selectByName(String name);

    boolean deleteByName(String name);

    List<ReportFile> selectList(ReportFile reportFile);

    void save(String file, String content);
}
