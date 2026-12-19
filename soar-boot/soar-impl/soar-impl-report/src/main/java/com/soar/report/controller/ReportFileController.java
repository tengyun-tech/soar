package com.soar.report.controller;

import com.bstek.ureport.provider.report.file.FileReportProvider;
import com.soar.auth.controller.SecurityController;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.github.pagehelper.PageInfo;
import com.soar.report.domain.ReportFile;
import com.soar.report.service.IReportFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 报表文件 Controller
 *
 * @author teyu
 * @date 2022-07-22
 */
@RestController
@RequestMapping("/report/file")
@Tag( name = "报表文件")
@Slf4j
public class ReportFileController extends SecurityController {

    private final IReportFileService reportFileService;
    private final FileReportProvider fileReportProvider;

    public ReportFileController(IReportFileService reportFileService, FileReportProvider fileReportProvider) {
        this.reportFileService = reportFileService;
        this.fileReportProvider = fileReportProvider;
    }

    /**
     * 查询报表列表
     */
    @PreAuthorize("hasAuthority('rpt:reportfile:list')")
    @GetMapping("/list")
    @Operation(summary = "查询报表列表")
    public TypedResult<TypedListData<ReportFile>> list(ReportFile reportFile) {
        startPage();
        List<ReportFile> list = reportFileService.selectList(reportFile);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }


    /**
     * 新增报表
     *
     * @param reportFile 报表
     * @return 操作结果
     */
    @Log(title = "报表", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('rpt:reportfile:add')")
    @PostMapping("/add")
    @Operation(summary = "新增报表")
    public TypedResult<Boolean> addSave(@RequestBody @Validated(AddGroup.class) ReportFile reportFile) {
        try {
            boolean result = reportFileService.insert(reportFile);
            return result
                    ? TypedResult.success("新增报表成功", true)
                    : TypedResult.error("新增报表失败", false);
        } catch (Exception e) {
            return TypedResult.error(e.getMessage(), null);
        }
    }

    /**
     * 保存编辑报表
     *
     * @param reportFile 报表
     * @return 操作结果
     */
    @Log(title = "报表", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('rpt:reportfile:edit')")
    @PostMapping("/edit")
    @Operation(summary = "保存编辑报表")
    public TypedResult<Boolean> editSave(@RequestBody @Validated(EditGroup.class) ReportFile reportFile) {
        try {
            boolean result = reportFileService.update(reportFile);
            return result
                    ? TypedResult.success("修改报表成功！", true)
                    : TypedResult.error("修改报表失败", false);
        } catch (Exception e) {
            return TypedResult.error(e.getMessage(), null);
        }
    }

    /**
     * 删除报表
     *
     * @param ids 报表ID
     * @return 操作结果
     */
    @Log(title = "报表", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('rpt:reportfile:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除报表")
    public TypedResult<Boolean> remove(@RequestParam("ids") Long[] ids) {
        boolean result = reportFileService.batchDelete(ids);
        return result
                ? TypedResult.success("删除报表成功", true)
                : TypedResult.error("删除报表失败", false);
    }

    /**
     * 同步文件系统中的报表
     *
     * @author Tengyun Tech
     * @date 2025/4/2 09:22
     */
    @PostMapping("sync")
    @PreAuthorize("hasAuthority('rpt:reportfile:add')")
    @Operation(summary = "同步文件系统中的报表")
    public TypedResult<Integer> sync() {
        if (fileReportProvider.disabled()) {
            return TypedResult.error("文件存储系统未启用", null);
        }
        List<com.bstek.ureport.provider.report.ReportFile> reportFiles = fileReportProvider.getReportFiles();
        int i = 0;
        for (com.bstek.ureport.provider.report.ReportFile reportFile : reportFiles) {
            String name = fileReportProvider.getPrefix() + reportFile.getName();
            ReportFile old = reportFileService.selectByName(name);
            if (old != null) {
                continue;
            }
            ReportFile newReportFile = new ReportFile();
            newReportFile.setType("1");
            newReportFile.setCode(extractCode(name));
            newReportFile.setName(name);
            newReportFile.setRemark(newReportFile.getCode());
            newReportFile.setCreatedBy(getUserId());
            newReportFile.setCreatedAt(reportFile.getUpdateDate());
            newReportFile.setUpdatedBy(getUserId());
            newReportFile.setUpdatedAt(reportFile.getUpdateDate());

            try {
                reportFileService.insertNoContent(newReportFile);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
            i++;
        }

        return TypedResult.success("共更新【" + i + "】条记录", i);
    }

    private String extractCode(String name) {
        if (name.contains(":")) {
            name = name.substring(name.indexOf(":") + 1);
        }
        if (name.contains(".")) {
            name = name.substring(0, name.indexOf("."));
        }
        return name;
    }
}
