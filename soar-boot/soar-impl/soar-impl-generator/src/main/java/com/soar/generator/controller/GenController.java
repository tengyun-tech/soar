package com.soar.generator.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.util.Convert;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.github.pagehelper.PageInfo;
import com.soar.generator.domain.GenTable;
import com.soar.generator.domain.GenTableColumn;
import com.soar.generator.service.IGenTableColumnService;
import com.soar.generator.service.IGenTableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.io.IOUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 代码生成操作处理
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/systool/gen")
@Tag(name = "代码生成")
public class GenController extends SecurityController {
    private final IGenTableService genTableService;
    private final IGenTableColumnService genTableColumnService;

    public GenController(IGenTableService genTableService, IGenTableColumnService genTableColumnService) {
        this.genTableService = genTableService;
        this.genTableColumnService = genTableColumnService;
    }

    /**
     * 获取数据表信息
     *
     * @param genTable 查询条件
     * @return 表信息
     */
    @PreAuthorize("hasAuthority('tool:gen:list')")
    @GetMapping("/list")
    @Operation(summary = "获取数据表信息")
    public TypedResult<TypedListData<GenTable>> list(GenTable genTable) {
        startPage();
        List<GenTable> list = genTableService.selectGenTableList(genTable);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 修改代码生成业务
     *
     * @param tableId 表id
     * @return 结果
     */
    @PreAuthorize("hasAuthority('tool:gen:list')")
    @GetMapping(value = "/{tableId}")
    @Operation(summary = "修改代码生成业务", parameters = {
            @Parameter(name = "tableId", description = "表ID")
    })
    public TypedResult<Map<String, Object>> getInfo(@PathVariable("tableId") Long tableId) {
        GenTable table = genTableService.selectGenTableById(tableId);
        List<GenTable> tables = genTableService.selectGenTableAll();
        List<GenTableColumn> list = genTableColumnService.selectGenTableColumnListByTableId(tableId);
        Map<String, Object> map = new HashMap<>(4);
        map.put("info", table);
        map.put("rows", list);
        map.put("tables", tables);
        return TypedResult.success(map);
    }

    /**
     * 查询数据库列表
     *
     * @param genTable
     * @return 数据库表分页列表
     * @author apple
     * @date 2022/6/30 23:56
     */
    @PreAuthorize("hasAuthority('tool:gen:list')")
    @GetMapping("/db/list")
    @Operation(summary = "查询数据库列表")
    public TypedResult<TypedListData<GenTable>> dataList(GenTable genTable) {
        startPage();
        List<GenTable> list = genTableService.selectDbTableList(genTable);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 查询数据表字段列表
     *
     * @param tableId
     * @return 数据表字段分页列表
     * @author apple
     * @date 2022/6/30 23:52
     */
    @PreAuthorize("hasAuthority('tool:gen:list')")
    @GetMapping(value = "/column/{tableId}")
    @Operation(summary = "查询数据表字段列表")
    public TypedResult<TypedListData<GenTableColumn>> columnList(@PathVariable("tableId") Long tableId) {
        List<GenTableColumn> list = genTableColumnService.selectGenTableColumnListByTableId(tableId);
        return TypedResult.list(list, list.size());
    }

    /**
     * 导入表结构（保存）
     *
     * @param tables 表名
     * @return 结果
     */
    @PreAuthorize("hasAuthority('tool:gen:list')")
    @Log(title = "代码生成", businessType = BusinessType.IMPORT)
    @PostMapping("/importTable")
    @Operation(summary = "导入表结构（保存）", parameters = {
            @Parameter(name = "tables", description = "表信息")
    })
    public TypedResult<Void> importTableSave(@RequestParam("tables") String[] tables) {
        // 查询表信息
        if (tables == null || tables.length == 0) {
            return TypedResult.error(ErrorCode.ERROR, "请先选择需要导入的表", null);
        }
        List<GenTable> tableList = genTableService.selectDbTableListByNames(tables);
        genTableService.importGenTable(tableList);
        return TypedResult.success((Void) null);
    }

    /**
     * 修改保存代码生成业务
     *
     * @param genTable 表信息
     * @return 结果
     */
    @PreAuthorize("hasAuthority('tool:gen:edit')")
    @Log(title = "代码生成", businessType = BusinessType.UPDATE)
    @PutMapping
    @Operation(summary = "修改保存代码生成业务")
    public TypedResult<Void> editSave(@Validated @RequestBody GenTable genTable) {
        genTableService.validateEdit(genTable);
        genTableService.updateGenTable(genTable);
        return TypedResult.success((Void) null);
    }

    /**
     * 删除代码生成
     *
     * @param tableIds 表id
     * @return 结果
     */
    @PreAuthorize("hasAuthority('tool:gen:remove')")
    @Log(title = "代码生成", businessType = BusinessType.DELETE)
    @DeleteMapping("/{tableIds}")
    @Operation(summary = "删除代码生成", parameters = {
            @Parameter(name = "tableIds", description = "表ID列表")
    })
    public TypedResult<Void> remove(@PathVariable("tableIds") Long[] tableIds) {
        genTableService.deleteGenTableByIds(tableIds);
        return TypedResult.success((Void) null);
    }

    /**
     * 预览代码
     *
     * @param tableId 表id
     * @return 结果
     */
    @PreAuthorize("hasAuthority('tool:gen:preview')")
    @GetMapping("/preview/{tableId}")
    @Operation(summary = "预览代码", parameters = {
            @Parameter(name = "tableId", description = "表ID")
    })
    public TypedResult<Map<String, String>> preview(@PathVariable("tableId") Long tableId) {
        Map<String, String> dataMap = genTableService.previewCode(tableId);
        return TypedResult.success(dataMap);
    }

    /**
     * 生成代码（下载方式）
     *
     * @param response
     * @param tableName
     * @return void
     * @author apple
     * @date 2022/6/30 23:56
     */
    @PreAuthorize("hasAuthority('tool:gen:code')")
    @Log(title = "代码生成", businessType = BusinessType.GENCODE)
    @GetMapping("/download/{tableName}")
    @Operation(summary = "生成代码（下载方式）", parameters = {
            @Parameter(name = "tableName", description = "表名")
    })
    public void download(HttpServletResponse response, @PathVariable("tableName") String tableName) throws IOException {
        byte[] data = genTableService.downloadCode(tableName);
        genCode(response, data);
    }

    /**
     * 生成代码（自定义路径）
     *
     * @param tableName 表名
     * @return 结果
     */
    @PreAuthorize("hasAuthority('tool:gen:code')")
    @Log(title = "代码生成", businessType = BusinessType.GENCODE)
    @GetMapping("/genCode/{tableName}")
    @Operation(summary = "生成代码（自定义路径）", parameters = {
            @Parameter(name = "tableName", description = "表名")
    })
    public TypedResult<Void> genCode(@PathVariable("tableName") String tableName) {
        genTableService.generatorCode(tableName);
        return TypedResult.success((Void) null);
    }


    /**
     * 同步数据库
     *
     * @param tableName 表明
     * @return 结果
     */
    @PreAuthorize("hasAuthority('tool:gen:edit')")
    @Log(title = "代码生成", businessType = BusinessType.UPDATE)
    @GetMapping("/syncDb/{tableName}")
    @Operation(summary = "同步数据库", parameters = {
            @Parameter(name = "tableName", description = "表名")
    })
    public TypedResult<Void> syncDb(@PathVariable("tableName") String tableName) {
        genTableService.syncDb(tableName);
        return TypedResult.success("数据同步成功！", null);
    }

    /**
     * 批量生成代码
     *
     * @param response
     * @param tableNames
     * @return void
     * @author apple
     * @date 2022/6/30 23:55
     */
    @PreAuthorize("hasAuthority('tool:gen:code')")
    @Log(title = "代码生成", businessType = BusinessType.GENCODE)
    @GetMapping("/batchGenCode")
    @Operation(summary = "批量生成代码", parameters = {
            @Parameter(name = "tableNames", description = "表名列表")
    })
    public void batchGenCode(HttpServletResponse response, @RequestParam("tableNames") String tableNames) throws IOException {
        String[] _tableNames = Convert.toStrArray(tableNames);
        if (_tableNames == null || _tableNames.length == 0) {
            IOUtils.write("table不能为空", response.getOutputStream());
            return;
        }
        byte[] data = genTableService.downloadCode(_tableNames);
        genCode(response, data);
    }

    /**
     * 获取最后的一次配置数据
     *
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/1/21 10:35
     */
    @PreAuthorize("hasAuthority('tool:gen:list')")
    @GetMapping("/latestConfig")
    @Operation(summary = "获取最后的一次配置数据", parameters = {
            @Parameter(name = "tableName", description = "表名")
    })
    public TypedResult<GenTable> latestConfig(String tableName) {
        return TypedResult.success(genTableService.selectLatestGenTable(tableName));
    }


    /**
     * 生成zip文件
     *
     * @param response 响应
     * @param data     数据
     * @throws IOException IO异常
     */
    private void genCode(HttpServletResponse response, byte[] data) throws IOException {
        response.reset();
        response.addHeader("Access-Control-Allow-Origin", "*");
        response.addHeader("Access-Control-Expose-Headers", "content-Disposition");
        response.setHeader("content-Disposition", "attachment; filename=\"soar.zip\"");
        response.addHeader("content-Length", "" + data.length);
        response.setContentType("application/octet-stream; charset=UTF-8");
        IOUtils.write(data, response.getOutputStream());
    }
}
