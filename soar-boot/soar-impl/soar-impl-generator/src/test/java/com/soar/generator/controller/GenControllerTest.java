package com.soar.generator.controller;

import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.generator.domain.GenTable;
import com.soar.generator.domain.GenTableColumn;
import com.soar.generator.service.IGenTableColumnService;
import com.soar.generator.service.IGenTableService;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GenControllerTest {

    private final IGenTableService genTableService = mock(IGenTableService.class);
    private final IGenTableColumnService genTableColumnService = mock(IGenTableColumnService.class);

    @Test
    void listInfoDataListAndColumnListUseTypedResponses() {
        GenTable genTable = genTable(1L, "sys_user");
        GenTable dbTable = genTable(2L, "sys_role");
        GenTableColumn column = column(10L, "user_name", "userName");

        when(genTableService.selectGenTableList(genTable)).thenReturn(List.of(genTable));
        when(genTableService.selectGenTableById(1L)).thenReturn(genTable);
        when(genTableService.selectGenTableAll()).thenReturn(List.of(genTable, dbTable));
        when(genTableColumnService.selectGenTableColumnListByTableId(1L)).thenReturn(List.of(column));
        when(genTableService.selectDbTableList(genTable)).thenReturn(List.of(dbTable));

        TestableGenController controller = new TestableGenController(genTableService, genTableColumnService);

        TypedResult<TypedListData<GenTable>> list = controller.list(genTable);
        TypedResult<Map<String, Object>> info = controller.getInfo(1L);
        TypedResult<TypedListData<GenTable>> dataList = controller.dataList(genTable);
        TypedResult<TypedListData<GenTableColumn>> columnList = controller.columnList(1L);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(genTable);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(info.getCode()).isZero();
        assertThat(info.getData()).containsEntry("info", genTable);
        assertThat(info.getData()).containsEntry("rows", List.of(column));
        assertThat(info.getData()).containsEntry("tables", List.of(genTable, dbTable));

        assertThat(dataList.getCode()).isZero();
        assertThat(dataList.getData().getRows()).containsExactly(dbTable);
        assertThat(dataList.getData().getTotal()).isEqualTo(1);

        assertThat(columnList.getCode()).isZero();
        assertThat(columnList.getData().getRows()).containsExactly(column);
        assertThat(columnList.getData().getTotal()).isEqualTo(1);
    }

    @Test
    void importEditRemovePreviewAndLatestConfigUseTypedResponses() {
        GenTable genTable = genTable(1L, "sys_user");
        GenTable imported = genTable(2L, "sys_role");
        Map<String, String> preview = new LinkedHashMap<>();
        preview.put("controller.java", "class DemoController {}");

        when(genTableService.selectDbTableListByNames(new String[]{"sys_user"})).thenReturn(List.of(imported));
        when(genTableService.previewCode(1L)).thenReturn(preview);
        when(genTableService.selectLatestGenTable("sys_user")).thenReturn(genTable);
        doNothing().when(genTableService).validateEdit(genTable);
        doNothing().when(genTableService).updateGenTable(genTable);
        doNothing().when(genTableService).deleteGenTableByIds(new Long[]{1L, 2L});

        TestableGenController controller = new TestableGenController(genTableService, genTableColumnService);

        TypedResult<Void> importMissing = controller.importTableSave(new String[0]);
        TypedResult<Void> importSuccess = controller.importTableSave(new String[]{"sys_user"});
        TypedResult<Void> edit = controller.editSave(genTable);
        TypedResult<Void> remove = controller.remove(new Long[]{1L, 2L});
        TypedResult<Map<String, String>> previewResult = controller.preview(1L);
        TypedResult<GenTable> latest = controller.latestConfig("sys_user");

        assertThat(importMissing.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(importMissing.getMsg()).isEqualTo("请先选择需要导入的表");
        assertThat(importMissing.getData()).isNull();

        assertThat(importSuccess.getCode()).isZero();
        assertThat(importSuccess.getData()).isNull();
        verify(genTableService).importGenTable(List.of(imported));

        assertThat(edit.getCode()).isZero();
        assertThat(edit.getData()).isNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getData()).isNull();

        assertThat(previewResult.getCode()).isZero();
        assertThat(previewResult.getData()).containsEntry("controller.java", "class DemoController {}");

        assertThat(latest.getCode()).isZero();
        assertThat(latest.getData()).isEqualTo(genTable);
    }

    @Test
    void genCodeAndSyncDbUseTypedResponses() {
        TestableGenController controller = new TestableGenController(genTableService, genTableColumnService);

        TypedResult<Void> genCode = controller.genCode("sys_user");
        TypedResult<Void> syncDb = controller.syncDb("sys_user");

        assertThat(genCode.getCode()).isZero();
        assertThat(genCode.getData()).isNull();
        assertThat(syncDb.getCode()).isZero();
        assertThat(syncDb.getMsg()).isEqualTo("数据同步成功！");

        verify(genTableService).generatorCode("sys_user");
        verify(genTableService).syncDb("sys_user");
    }

    private GenTable genTable(Long id, String tableName) {
        GenTable table = new GenTable();
        table.setId(id);
        table.setTableName(tableName);
        table.setTableComment(tableName + " comment");
        table.setClassName("SysUser");
        table.setPackageName("com.soar.demo");
        table.setModuleName("system");
        table.setBusinessName("user");
        table.setFunctionName("用户");
        table.setFunctionAuthor("tester");
        return table;
    }

    private GenTableColumn column(Long id, String columnName, String javaField) {
        GenTableColumn column = new GenTableColumn();
        column.setId(id);
        column.setColumnName(columnName);
        column.setJavaField(javaField);
        column.setColumnComment(columnName + " comment");
        return column;
    }

    static class TestableGenController extends GenController {
        TestableGenController(IGenTableService genTableService, IGenTableColumnService genTableColumnService) {
            super(genTableService, genTableColumnService);
        }

        @Override
        protected void startPage() {
        }
    }
}
