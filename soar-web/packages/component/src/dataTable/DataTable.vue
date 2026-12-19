<script setup lang="ts">
import {download, filterParams} from "@soar/core/common/utils";
import {useDevice} from "@soar/shared/utils/device";
import {reactive, ref} from "vue";
import {ArrowDown, Warning} from "@element-plus/icons-vue";
import type {
    DataTableOptionsType,
    DataTablePaginationType,
    DataTableColumnType,
    SpanMethodProps,
} from "@soar/component/dataTable/DataTableType";
import ExpandDom from "@soar/component/common/ExpandDom";
import {fnv1aHash} from "@soar/shared/utils/str";
import useDict from "@soar/core/composables/useDict";

const {dictValue} = useDict();

const props = defineProps<{
    api?: any;
    exportApi?: any;
    columns: DataTableColumnType[];
    operates?: any;
    pagination?: DataTablePaginationType;
    options?: DataTableOptionsType;
    query?: any;
    empty?: "image" | "text";
    selectable?: any;
}>();

const isLoading = ref(false);

// eslint-disable-next-line vue/no-setup-props-destructure
const {
    api,
    exportApi,
    columns,
    operates,
    pagination: _pagination,
    options: _options,
    query,
    empty,
    selectable,
} = props;

let emptyText = "未查询，请点击搜索按钮";
const options: DataTableOptionsType = Object.assign(
    {
        stripe: false, // 是否为斑马纹 table
        loading: false, // 是否添加表格loading加载动画
        highlightCurrentRow: false, // 是否支持当前行高亮显示
        multipleSelect: false, // 是否支持列表项选中功能
        type: null,
        width: "55px",
        pageSize: 10,
        defaultSort: {
            prop: "id",
            order: "desc",
        },
        canFetch: true,
        border: false,
        toolbartype: null,
        rowStyle: null,
        rowClassName: null,
        reserveSelection: true,
        showHeader: true,
    },
    _options
);

let spanRanges: {
    [x in string]: {
        [x in string]: [{ start: number; rows: number; lastRow: number }];
    };
} = {};
const spanColumns: string[] = [];
const camelStyleColumns: any = {};
columns.forEach((col) => {
    if(col.prop) {
        if (col.autoSpan) {
            spanColumns.push(col.prop);
        }
        camelStyleColumns[col.prop] = col.isCamelStyle || false;
    }
});

const emit = defineEmits([
    "update:pagination",
    "handleSelectionChange",
    "handle-selection-change",
    "rowClick",
    "row-click",
    "handleData",
    "handle-data",
]);

const {isMobile} = useDevice();
const list = ref([]);
const multipleSelection = ref([]); // 多行选中
const multipleTable = ref(null);

let conpageSize = 10;
if (options.pageSize) conpageSize = options.pageSize;
//let isDesc="asc";
//if(options.defaultSort.order==='desc' && options.defaultSort.order!='undefined')
//  isDesc='Asc'
//else
// isDesc='Desc'
const pagination: DataTablePaginationType = reactive(
    Object.assign(
        {
            //分页参数
            pageNum: 1,
            pageSize: conpageSize,
            pageArray: [
                Math.ceil(conpageSize * 0.5),
                conpageSize,
                conpageSize * 3,
                conpageSize * 5,
                conpageSize * 10,
            ],
            total: 0,
            isAsc: options.defaultSort?.order || "desc",
            orderByColumn: options.defaultSort?.prop,
        },
        _pagination
    )
);

// 切换每页显示的数量
function handleSizeChange(size: number) {
    if (pagination) {
        pagination.pageNum = 1;
        pagination.pageSize = size;
        change();
    }
}

// 切换页码
function handleIndexChange(pageNum: number) {
    if (pagination) {
        pagination.pageNum = pageNum;
        change();
    }
}

function sortChange(column: any) {
    if (column) {
        pagination.isCamelStyle = camelStyleColumns[column.prop];
        pagination.orderByColumn = column.prop;
        if (column.order == "descending" || column.order == "desc") {
            pagination.isAsc = "desc";
        } else if (column.order == "ascending" || column.order == "asc") {
            pagination.isAsc = "asc";
        } else {
            delete pagination["isAsc"];
        }
    } else {
        delete pagination["orderByColumn"];
        delete pagination["isAsc"];
    }
    change();
}

function change() {
    fetchData();
    emit("update:pagination", pagination);
}

// 多行选中
function handleSelectionChange(val: any) {
    multipleSelection.value = val;
    emit("handle-selection-change", val);
    emit("handleSelectionChange", val);
}

function rowClick(val: any) {
    emit("rowClick", val);
    emit("row-click", val);
}

// function toggleSelection(row: any) {
//   if (row) {
//     (multipleTable.value as any).toggleRowSelection(row);
//   } else {
//     (multipleTable.value as any).clearSelection();
//   }
// }

function handleParams() {
    let _options: any = {};
    if (query) {
        _options = query.value || query;
    }
    if (pagination) {
        _options.isCamelStyle = pagination.isCamelStyle;
        _options.pageNum = pagination.pageNum;
        _options.pageSize = pagination.pageSize;
        if (pagination.orderByColumn)
            _options.orderByColumn = pagination.orderByColumn;
        if (pagination.isAsc) _options.isAsc = pagination.isAsc;
    }
    if (
        (typeof _options.orderByColumn == "undefined" ||
            _options.orderByColumn == null) &&
        options.defaultSort
    ) {
        _options.orderByColumn = options.defaultSort.prop;
    }
    if (!_options.isAsc) {
        if (options.defaultSort && options.defaultSort.order) {
            _options.isAsc = options.defaultSort.order;
        }
    }
    if (_options.isAsc === "descending") {
        _options.isAsc = "desc";
    }
    if (_options.isAsc === "ascending") {
        _options.isAsc = "asc";
    }

    if (_options.isAsc != "asc") {
        _options.isAsc = "desc";
    }
    return filterParams(_options);
}

function fetchData() {
    isLoading.value = true;
    //@ts-ignore
    window.isTableLoading = true;
    clearSelection();
    api(handleParams())
        .then(
            (res: any) => {
                if (
                    res.data.rows &&
                    res.data.rows.length === 0 &&
                    res.data.total !== 0
                ) {
                    //如果当前页数据为空，并且总条数大于0，那么改变页码，刷新数据
                    pagination.pageNum = pagination.pageNum - 1;
                    refresh();
                }
                if (!res.data.rows || res.data.rows.length == 0) {
                    emptyText = "暂无数据";
                }
                list.value = res.data.rows;
                calcSpan();
                pagination.total = res.data.total;
                handleEvent(res.data.rows, res.data.total);
                isLoading.value = false;
                //@ts-ignore
                window.isTableLoading = false;
            },
            () => {
                isLoading.value = false;
                //@ts-ignore
                window.isTableLoading = false;
            }
        )
        .catch((e: any) => {
            console.error(e);
            isLoading.value = false;
            //@ts-ignore
            window.isTableLoading = false;
        });
}

function handleEvent(val: any, total: any) {
    emit("handle-data", val, total);
    emit("handleData", val, total);
}

function refresh() {
    fetchData();
}

/**
 * 计算合并行
 */
function calcSpan() {
    spanRanges = {};
    if (spanColumns && spanColumns.length > 0) {
        for (let index = 0; index < list.value.length; index++) {
            const item = list.value[index];
            for (let i = 0; i < spanColumns.length; i++) {
                const colName = spanColumns[i];
                const value = item[colName];
                if (!spanRanges[colName]) {
                    //说明是第一条数据
                    spanRanges[colName] = {};
                }
                if (!spanRanges[colName][value]) {
                    spanRanges[colName][value] = [
                        {start: index, rows: 0, lastRow: index - 1},
                    ];
                }
                let len = spanRanges[colName][value].length;
                let lastOne = spanRanges[colName][value][len - 1];
                //已经存在的情况下，需要判断是不是连续，如果不连续，需要重新创建一个合并区域
                if (lastOne.lastRow != index - 1) {
                    lastOne = {start: index, rows: 0, lastRow: index};
                    spanRanges[colName][value].push(lastOne);
                }
                lastOne.rows = lastOne.rows + 1;
                lastOne.lastRow = index;
            }
        }
    }
}

function spanMethod(props: SpanMethodProps) {
    //先判断列是否存在自动合并
    if (spanRanges[props.column.property]) {
        //判断当前行是否需要合并
        const val = props.row[props.column.property];
        const ranges = spanRanges[props.column.property][val];
        if (ranges) {
            for (let i = 0; i < ranges.length; i++) {
                const range = ranges[i];
                if (range && range.rows > 1) {
                    //存在合并
                    if (range.start == props.rowIndex) {
                        //是开始行，做合并操作
                        return [range.rows, 1];
                    } else if (
                        props.rowIndex > range.start &&
                        props.rowIndex < range.start + range.rows
                    ) {
                        //被合并掉的行，不需要这个td了
                        return [0, 0];
                    }
                }
            }
        }
    }
    return [1, 1];
}

function getCount() {
    return pagination.total;
}

function getRowKeys(row: any) {
    if (row.id) {
        return row.id;
    }
    //在没有id的情况下，将内容生成hash作为key
    let str = "";
    for (let key in row) {
        if (row[key]) {
            str += key + "=" + row[key];
        }
    }
    let hash = String(fnv1aHash(str));
    return "hash_" + hash;
}

function toggleRowSelection(rows: any[], state = true) {
    if (rows && rows.length > 0 && multipleTable && multipleTable.value) {
        rows.forEach((item) => {
            (multipleTable.value as any).toggleRowSelection(item, state);
        });
    }
}

function clearSelection() {
    if (
        multipleTable.value &&
        multipleSelection.value &&
        multipleSelection.value.length > 0
    ) {
        (multipleTable.value as any).clearSelection();
    }
    emit("handle-selection-change", []);
}

function indexMethod(index: number) {
    const currentPage = pagination.pageNum;
    const pageSize = pagination.pageSize;
    return index + 1 + (currentPage - 1) * pageSize;
}

/**
 * 导出数据
 */
function exportData() {
    exportDialogVisible.value = true;
}

const exportDialogVisible = ref(false);

function exportDataPages(pages: number) {
    const params = handleParams();
    params["exportPageNum"] = pages;
    exportApi(params).then((response: any) => {
        if (response && response.data) {
            download(response.data.fileName);
            exportDialogVisible.value = false;
        }
    });
}

if (options.canFetch) {
    change();
}
defineExpose({
    refresh,
    getCount,
    toggleRowSelection,
    clearSelection,
    exportData,
});
</script>
<template>
    <div class="data-table">
        <!-- 选择隐藏列配置列面板 -->
        <!--<el-table-column fixed type="index" align="center">
        <template #header>
           <el-popover placement="bottom" :width="600" :visible="visible">

             <transition name="fade">
               <div>
                 <div>选择显示字段</div>
                 <div>
                   <el-checkbox
                     v-for="(column, index) in columns"
                     :key="index"
                     v-model="column.prop"
                     >{{ column.label }}</el-checkbox
                   >
                 </div>
               </div>
             </transition>
             <div style="text-align: right; margin: 0">
               <el-button size="small" type="text" @click="visible = false"
                 >取消</el-button
               >
               <el-button size="small" type="primary" plain @click="saveColumn"
                 >确定</el-button
               >
             </div>
             <template #reference>
               <i
                 class="el-icon-setting"
                 style="font-size: 22px; cursor: pointer"
                 @click="visible = true"
               ></i>
             </template>
           </el-popover>
         </template>
       </el-table-column>-->
        <div class="table-content">
            <el-table
                id="zTable"
                ref="multipleTable"
                v-loading="isLoading"
                element-loading-background="rgba(255, 255, 255, 1)"
                element-loading-text="数据加载中，请稍候..."
                :data="list"
                :stripe="options.stripe"
                :border="options.border"
                :default-sort="{ prop: 'id', order: 'descending' }              "
                :row-style="options.rowStyle"
                :cell-style="{ textAlign: options.cellAlign }"
                :row-class-name="options.rowClassName"
                :height="options.height"
                :span-method="spanMethod"
                :row-key="getRowKeys"
                @row-click="rowClick"
                @sort-change="sortChange"
                @selection-change="handleSelectionChange"
                :show-header="options.showHeader"
                :header-cell-style="{
                    background: 'rgb(241,241,241,1)',
                    color: '#262626',
                    textAlign: options.headercelltextAlign,
                }"
            >
                <template #empty>
                    <el-empty
                        :description="emptyText || '暂无数据'"
                        v-if="empty !== 'text'"
                    />
                    <span v-else>{{ emptyText || "暂无数据" }}</span>
                </template>

                <!--region 选择框-->
                <el-table-column
                    v-if="options.multipleSelect"
                    v-bind:type="options.type || 'selection'"
                    align="center"
                    header-align="center"
                    style="width: 56px"
                    :reserve-selection="options.reserveSelection"
                    :selectable="selectable"
                >
                    <!--region 展开行-->
                    <template #default="props" v-if="options.type === 'expand'">
                        <el-row class="select-list">
                            <el-form
                                :span="24"
                                :inline="true"
                                :label-position="'right'"
                                style="background-color: #ffffff; width: 100%"
                                label-width="140px"
                            >
                                <el-row
                                    :gutter="10"
                                    type="flex"
                                    class="grid-one-contentheight"
                                    justify="start"
                                    style="flex-wrap: wrap; flex-direction: row"
                                >
                                    <el-col
                                        :span="8"
                                        v-for="(column, index) in columns"
                                        :key="index"
                                    >
                                        <el-form-item :label="column.label">
                                            <el-input
                                                v-model="props.row[column.prop||'']"
                                                style="width: 240px"
                                                clearable
                                            />
                                        </el-form-item>
                                    </el-col>
                                </el-row>
                            </el-form>
                        </el-row>
                    </template>
                </el-table-column>
                <!--endregion-->
                <!--region 数据列-->
                <template v-for="(column, index) in columns" v-bind:key="index">
                    <!--yangzn加入了隐藏列简单功能v-if="column.show!==false"，参数show，true/false--->
                    <el-table-column
                        v-if="column.type === 'checkbox'"
                        :label="column.label"
                        :width="column.width || 'auto'"
                        :min-width="column.minWidth || 40"
                        :align="column.align"
                        :style="{ minwidth: column.minWidth }"
                        :header-align="column.align"
                    >
                        <template #default="scope">
                            <el-checkbox
                                true-value="1"
                                disabled
                                v-model="scope.row[column.prop||'']"
                            ></el-checkbox>
                        </template>
                    </el-table-column>
                    <el-table-column
                        v-else-if="column.type == 'index'"
                        type="index"
                        :label="column.label"
                        :align="column.align"
                        :header-align="column.align"
                        :index="indexMethod"
                    />

                    <el-table-column
                        v-else-if="
                            column.show !== false && column.type !== 'checkbox'
                        "
                        :prop="column.prop"
                        :label="column.label"
                        :align="column.align"
                        :header-align="column.align"
                        :sortable="column.sortable"
                        :show-overflow-tooltip="column.showOverflowTooltip"
                        :width="column.width"
                        :key="index"
                        :fixed="column.fixed"
                        :min-width="column.minWidth || 40"
                        :isCamelStyle="column.isCamelStyle"
                    >
                        <template #header v-if="column.showTooltip">
                            {{
                                column.label
                            }}<i
                            class="el-icon-info"
                            style="color: #76bb94; margin-left: 5px"
                        ></i>
                        </template>
                        <template #default="scope">
                            <el-tooltip
                                class="item"
                                effect="light"
                                placement="bottom-start"
                                popper-class="my-tooltip"
                                :disabled="!column.showTooltip"
                            >
                                <template v-slot:content v-if="typeof column.tooltipcontent =='function'">
                                    <div v-html="column.tooltipcontent(scope.row)"/>
                                </template>
                                <template v-slot:content v-else>{{
                                        column.tooltipcontent
                                    }}
                                </template>
                                <template v-if="!column.render">
                                    <template v-if="column.formatter">
                                        <span v-html="column.formatter(scope.row,column)"/>
                                    </template>
                                    <template v-else>
                                        <span v-if="column.dictType">{{
                                                dictValue(
                                                    column.dictType,
                                                    scope.row[column.prop||'']
                                                )
                                            }}</span>
                                        <span v-else>
                                            <span
                                                v-if="column.useHtml"
                                                v-html="scope.row[column.prop||'']"
                                            />
                                            <template v-else>{{
                                                    scope.row[column.prop||'']
                                                }}</template>
                                        </span>
                                    </template>
                                </template>
                                <template v-else>
                                    <expand-dom
                                        :column="column"
                                        :row="scope.row"
                                        :render="column.render"
                                        :index="index"
                                    />
                                </template>
                            </el-tooltip>
                        </template>
                    </el-table-column>
                </template>

                <!--endregion-->
                <!--region 按钮操作组-->
                <el-table-column
                    :label="
                        operates.title === undefined ? '操作' : operates.title
                    "
                    fixed="right"
                    align="center"
                    :width="
                        (operates.width === undefined ||
                            operates.width === 'auto') &&
                        operates.list
                            ? operates.list.length * 80
                            : operates.width
                    "
                    v-if="operates && operates.list && operates.list.length > 0"
                >
                    <template #default="scope">
                        <div
                            v-if="
                                options.toolbartype !== 'notgroup' &&
                                operates.list.length > 1
                            "
                            class="operate-list group"
                        >
                            <el-button-group>
                                <template
                                    v-for="(btn, key) in operates.list"
                                    :key="key"
                                >
                                    <template v-if="!btn.render">
                                        <template
                                            v-if="
                                                typeof btn.show == 'boolean'
                                                    ? btn.show
                                                    : !btn.show ||
                                                      btn.show(
                                                          scope.$index,
                                                          scope.row
                                                      )
                                            "
                                        >
                                            <template
                                                v-if="
                                                    btn.children &&
                                                    btn.children.length > 0
                                                "
                                            >
                                                <el-dropdown>
                                                    <el-button
                                                        v-if="btn.owner"
                                                        :type="btn.type"
                                                        size="small"
                                                        :icon="btn.icon"
                                                        :title="btn.title"
                                                        :plain="btn.plain"
                                                        class="full-border"
                                                        v-permission="
                                                            btn.permission
                                                        "
                                                        v-owner="
                                                            btn.owner(
                                                                scope.$index,
                                                                scope.row
                                                            )
                                                        "
                                                        :disabled="
                                                            typeof(btn.disabled)!=='undefined'?btn.disabled(
                                                        scope.$index,
                                                        scope.row
                                                    ):btn.disabled
                                                        "
                                                    >
                                                        {{ typeof(btn.label)=="function"?btn.label(scope.$index,scope.row):btn.label }}
                                                        <el-icon
                                                            class="el-icon--right"
                                                        >
                                                            <ArrowDown/>
                                                        </el-icon>
                                                    </el-button>
                                                    <el-button
                                                        v-else
                                                        :type="btn.type"
                                                        size="small"
                                                        :icon="btn.icon"
                                                        :title="btn.title"
                                                        :plain="btn.plain"
                                                        class="full-border"
                                                        v-permission="
                                                            btn.permission
                                                        "
                                                        :disabled="
                                                            typeof(btn.disabled)!=='undefined'?btn.disabled(
                                                        scope.$index,
                                                        scope.row
                                                    ):btn.disabled
                                                        "
                                                    >
                                                        {{ typeof(btn.label)=="function"?btn.label(scope.$index,scope.row):btn.label }}
                                                        <el-icon
                                                            class="el-icon--right"
                                                        >
                                                            <ArrowDown/>
                                                        </el-icon>
                                                    </el-button>
                                                    <template #dropdown>
                                                        <el-dropdown-menu>
                                                            <template
                                                                v-for="(
                                                                    child,
                                                                    childKey
                                                                ) in btn.children"
                                                                :key="childKey"
                                                            >
                                                                <template
                                                                    v-if="
                                                                        typeof child.show ==
                                                                            'boolean'
                                                                            ? child.show
                                                                            : !child.show ||
                                                                              child.show(
                                                                                  scope.$index,
                                                                                  scope.row
                                                                              )
                                                                    "
                                                                >
                                                                    <el-dropdown-item
                                                                        v-if="
                                                                            child.owner
                                                                        "
                                                                        v-permission="
                                                                            child.permission
                                                                        "
                                                                        v-owner="
                                                                            child.owner(
                                                                                scope.$index,
                                                                                scope.row
                                                                            )
                                                                        "
                                                                        :disabled="
                                                                            child.disabled &&
                                                                            child.disabled(
                                                                                scope.$index,
                                                                                scope.row
                                                                            )
                                                                        "
                                                                        @click.prevent="
                                                                            child.method &&
                                                                            child.method(
                                                                                childKey,
                                                                                scope.row
                                                                            )
                                                                        "
                                                                    >
                                                                        <template
                                                                            v-if="
                                                                                child.formatter
                                                                            "
                                                                        >
                                                                            <span
                                                                                v-html="
                                                                                    child.formatter(
                                                                                        scope.row,
                                                                                        child
                                                                                    )
                                                                                "
                                                                            />
                                                                        </template>
                                                                        <template
                                                                            v-else
                                                                        >
                                                                            {{ typeof(child.label)=="function"?child.label(scope.$index,scope.row):child.label }}
                                                                        </template>
                                                                    </el-dropdown-item>
                                                                    <el-dropdown-item
                                                                        v-else
                                                                        v-permission="
                                                                            child.permission
                                                                        "
                                                                        :disabled="
                                                                            child.disabled &&
                                                                            child.disabled(
                                                                                scope.$index,
                                                                                scope.row
                                                                            )
                                                                        "
                                                                        @click.prevent="
                                                                            child.method &&
                                                                            child.method(
                                                                                childKey,
                                                                                scope.row
                                                                            )
                                                                        "
                                                                    >
                                                                        <template
                                                                            v-if="
                                                                                child.formatter
                                                                            "
                                                                        >
                                                                            <span
                                                                                v-html="
                                                                                    child.formatter(
                                                                                        scope.row,
                                                                                        child
                                                                                    )
                                                                                "
                                                                            />
                                                                        </template>
                                                                        <template
                                                                            v-else
                                                                        >
                                                                            {{ typeof(child.label)=="function"?child.label(scope.$index,scope.row):child.label }}
                                                                        </template>
                                                                    </el-dropdown-item>
                                                                </template>
                                                            </template>
                                                        </el-dropdown-menu>
                                                    </template>
                                                </el-dropdown>
                                            </template>
                                            <template v-else>
                                                <el-button
                                                    v-if="btn.owner"
                                                    :type="btn.type"
                                                    size="small"
                                                    :icon="btn.icon"
                                                    :title="btn.title"
                                                    v-permission="
                                                        btn.permission
                                                    "
                                                    v-owner="
                                                        btn.owner(
                                                            scope.$index,
                                                            scope.row
                                                        )
                                                    "
                                                    :disabled="
                                                        typeof(btn.disabled)!=='undefined'?btn.disabled(
                                                        scope.$index,
                                                        scope.row
                                                    ):btn.disabled
                                                    "
                                                    :plain="btn.plain"
                                                    @click.prevent="
                                                        btn.method(
                                                            key,
                                                            scope.row
                                                        )
                                                    "
                                                >
                                                    <template
                                                        v-if="btn.formatter"
                                                    >
                                                        <span
                                                            v-html="
                                                                btn.formatter(
                                                                    scope.row,
                                                                    btn
                                                                )
                                                            "
                                                        />
                                                    </template>
                                                    <template v-else>
                                                        {{ typeof(btn.label)=="function"?btn.label(scope.$index,scope.row):btn.label }}
                                                    </template>
                                                </el-button>
                                                <el-button
                                                    v-else
                                                    :type="btn.type"
                                                    size="small"
                                                    :icon="btn.icon"
                                                    v-permission="
                                                        btn.permission
                                                    "
                                                    :title="btn.title"
                                                    :disabled="
                                                        typeof(btn.disabled)!=='undefined'?btn.disabled(
                                                        scope.$index,
                                                        scope.row
                                                    ):btn.disabled
                                                    "
                                                    :plain="btn.plain"
                                                    @click.prevent="
                                                        btn.method(
                                                            key,
                                                            scope.row
                                                        )
                                                    "
                                                >
                                                    <template
                                                        v-if="btn.formatter"
                                                    >
                                                        <span
                                                            v-html="
                                                                btn.formatter(
                                                                    scope.row,
                                                                    btn
                                                                )
                                                            "
                                                        />
                                                    </template>
                                                    <template v-else>
                                                        {{ typeof(btn.label)=="function"?btn.label(scope.$index,scope.row):btn.label }}
                                                    </template>
                                                </el-button>
                                            </template>
                                        </template>
                                    </template>
                                    <template v-else>
                                        <expand-dom
                                            v-if="btn.owner"
                                            :column="btn"
                                            :row="scope.row"
                                            :render="btn.render"
                                            :index="key"
                                            v-permission="btn.permission"
                                            v-owner="
                                                btn.owner(
                                                    scope.$index,
                                                    scope.row
                                                )
                                            "
                                        />
                                        <expand-dom
                                            v-else
                                            :column="btn"
                                            :row="scope.row"
                                            :render="btn.render"
                                            :index="key"
                                            v-permission="btn.permission"
                                        />
                                    </template>
                                </template>
                            </el-button-group>
                        </div>
                        <div v-else class="operate-list not-group">
                            <template
                                v-for="(btn, key) in operates.list"
                                :key="key"
                            >
                                <template v-if="!btn.render">
                                    <template
                                        v-if="
                                            typeof btn.show == 'boolean'
                                                ? btn.show
                                                : !btn.show ||
                                                  btn.show(
                                                      scope.$index,
                                                      scope.row
                                                  )
                                        "
                                    >
                                        <template
                                            v-if="
                                                btn.children &&
                                                btn.children.length > 0
                                            "
                                        >
                                            <el-dropdown>
                                                <el-button
                                                    v-if="btn.owner"
                                                    :type="btn.type"
                                                    size="small"
                                                    :icon="btn.icon"
                                                    :title="btn.title"
                                                    :plain="btn.plain"
                                                    class="full-border"
                                                    v-permission="
                                                        btn.permission
                                                    "
                                                    v-owner="
                                                        btn.owner(
                                                            scope.$index,
                                                            scope.row
                                                        )
                                                    "
                                                    :disabled="
                                                        typeof(btn.disabled)!=='undefined'?btn.disabled(
                                                        scope.$index,
                                                        scope.row
                                                    ):btn.disabled
                                                    "
                                                >
                                                    {{ typeof(btn.label)=="function"?btn.label(scope.$index,scope.row):btn.label }}
                                                    <el-icon
                                                        class="el-icon--right"
                                                    >
                                                        <ArrowDown/>
                                                    </el-icon>
                                                </el-button>
                                                <el-button
                                                    v-else
                                                    :type="btn.type"
                                                    size="small"
                                                    :icon="btn.icon"
                                                    :title="btn.title"
                                                    :plain="btn.plain"
                                                    class="full-border"
                                                    v-permission="
                                                        btn.permission
                                                    "
                                                    :disabled="
                                                        typeof(btn.disabled)!=='undefined'?btn.disabled(
                                                        scope.$index,
                                                        scope.row
                                                    ):btn.disabled
                                                    "
                                                >
                                                    {{ typeof(btn.label)=="function"?btn.label(scope.$index,scope.row):btn.label }}
                                                    <el-icon
                                                        class="el-icon--right"
                                                    >
                                                        <ArrowDown/>
                                                    </el-icon>
                                                </el-button>
                                                <template #dropdown>
                                                    <el-dropdown-menu>
                                                        <template
                                                            v-for="(
                                                                child,
                                                                childKey
                                                            ) in btn.children"
                                                            :key="childKey"
                                                        >
                                                            <template
                                                                v-if="
                                                                    typeof child.show ==
                                                                        'boolean'
                                                                        ? child.show
                                                                        : !child.show ||
                                                                          child.show(
                                                                              scope.$index,
                                                                              scope.row
                                                                          )
                                                                "
                                                            >
                                                                <el-dropdown-item
                                                                    v-if="
                                                                        child.owner
                                                                    "
                                                                    v-permission="
                                                                        child.permission
                                                                    "
                                                                    v-owner="
                                                                        child.owner(
                                                                            scope.$index,
                                                                            scope.row
                                                                        )
                                                                    "
                                                                    :disabled="
                                                                        child.disabled &&
                                                                        child.disabled(
                                                                            scope.$index,
                                                                            scope.row
                                                                        )
                                                                    "
                                                                    @click.prevent="
                                                                        child.method &&
                                                                        child.method(
                                                                            childKey,
                                                                            scope.row
                                                                        )
                                                                    "
                                                                >
                                                                    <template
                                                                        v-if="
                                                                            child.formatter
                                                                        "
                                                                    >
                                                                        <span
                                                                            v-html="
                                                                                child.formatter(
                                                                                    scope.row,
                                                                                    child
                                                                                )
                                                                            "
                                                                        />
                                                                    </template>
                                                                    <template
                                                                        v-else
                                                                    >
                                                                        {{ typeof(child.label)=="function"?child.label(scope.$index,scope.row):child.label }}
                                                                    </template>
                                                                </el-dropdown-item>
                                                                <el-dropdown-item
                                                                    v-else
                                                                    v-permission="child.permission"
                                                                    :disabled="
                                                                        child.disabled &&
                                                                        child.disabled(
                                                                            scope.$index,
                                                                            scope.row
                                                                        )
                                                                    "
                                                                    @click.prevent="
                                                                        child.method &&
                                                                        child.method(
                                                                            childKey,
                                                                            scope.row
                                                                        )
                                                                    "
                                                                >
                                                                    <template
                                                                        v-if="
                                                                            child.formatter
                                                                        "
                                                                    >
                                                                        <span
                                                                            v-html="
                                                                                child.formatter(
                                                                                    scope.row,
                                                                                    child
                                                                                )
                                                                            "
                                                                        />
                                                                    </template>
                                                                    <template
                                                                        v-else
                                                                    >
                                                                        {{ typeof(child.label)=="function"?child.label(scope.$index,scope.row):child.label }}
                                                                    </template>
                                                                </el-dropdown-item>
                                                            </template>
                                                        </template>
                                                    </el-dropdown-menu>
                                                </template>
                                            </el-dropdown>
                                        </template>
                                        <template v-else>
                                            <el-button
                                                v-if="btn.owner"
                                                :type="btn.type"
                                                size="small"
                                                :icon="btn.icon"
                                                v-permission="btn.permission"
                                                v-owner="
                                                    btn.owner(
                                                        scope.$index,
                                                        scope.row
                                                    )
                                                "
                                                :title="btn.title"
                                                :disabled="
                                                    typeof(btn.disabled)!=='undefined'?btn.disabled(
                                                        scope.$index,
                                                        scope.row
                                                    ):btn.disabled
                                                "
                                                :plain="btn.plain"
                                                @click.prevent="
                                                    btn.method(key, scope.row)
                                                "
                                            >
                                                <template v-if="btn.formatter">
                                                    <span
                                                        v-html="
                                                            btn.formatter(
                                                                scope.row,
                                                                btn
                                                            )
                                                        "
                                                    />
                                                </template>
                                                <template v-else>
                                                    {{ typeof(btn.label)=="function"?btn.label(scope.$index,scope.row):btn.label }}
                                                </template>
                                            </el-button>
                                            <el-button
                                                v-else
                                                :type="btn.type"
                                                size="small"
                                                :icon="btn.icon"
                                                v-permission="btn.permission"
                                                :title="btn.title"
                                                :disabled="
                                                    typeof(btn.disabled)!=='undefined'?btn.disabled(
                                                        scope.$index,
                                                        scope.row
                                                    ):btn.disabled
                                                "
                                                :plain="btn.plain"
                                                @click.prevent="
                                                    btn.method(key, scope.row)
                                                "
                                            >
                                                <template v-if="btn.formatter">
                                                    <span
                                                        v-html="
                                                            btn.formatter(
                                                                scope.row,
                                                                btn
                                                            )
                                                        "
                                                    />
                                                </template>
                                                <template v-else>
                                                    {{ typeof(btn.label)=="function"?btn.label(scope.$index,scope.row):btn.label }}
                                                </template>
                                            </el-button>
                                        </template>
                                    </template>
                                </template>
                                <template v-else>
                                    <expand-dom
                                        v-if="btn.owner"
                                        :column="btn"
                                        :row="scope.row"
                                        :render="btn.render"
                                        :index="key"
                                        v-permission="btn.permission"
                                        v-owner="
                                            btn.owner(scope.$index, scope.row)
                                        "
                                    />
                                    <expand-dom
                                        v-else
                                        :column="btn"
                                        :row="scope.row"
                                        :render="btn.render"
                                        :index="key"
                                        v-permission="btn.permission"
                                    />
                                </template>
                            </template>
                        </div>
                    </template>
                </el-table-column>
                <!--endregion-->
            </el-table>
        </div>
        <!--region 分页-->
        <el-pagination
            v-show="pagination && pagination.show != false"
            class="pageRow"
            :style="{ 'text-align': isMobile ? 'center' : 'right' }"
            v-model:current-page="pagination.pageNum"
            v-model:page-size="pagination.pageSize"
            :page-sizes="pagination.pageArray"
            :small="isMobile"
            background
            :layout="
                isMobile
                    ? 'prev, pager, next, jumper'
                    : 'total,sizes, prev, pager, next, jumper'
            "
            :total="pagination.total"
            @size-change="handleSizeChange"
            @current-change="handleIndexChange"
            hide-on-single-page
        />
    </div>
    <el-dialog
        v-model="exportDialogVisible"
        title="导出数据"
        width="500"
        class="normal"
    >
        <span
        ><el-icon
            size="20"
            color="#db921a"
            style="vertical-align: top; margin-right: 6px"
        ><Warning/></el-icon
        >确定要导出当前查询的数据吗？</span
        >
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="exportDataPages(pagination.pageNum)"
                >当前页
                </el-button
                >
                <el-button type="primary" @click="exportDataPages(0)"
                >全部
                </el-button
                >
            </div>
        </template>
    </el-dialog>
</template>
<style scoped lang="scss">
.data-table {
    width: calc(100%);

    .table-content {
        flex: 1;
    }

    .pageRow {
        margin: 10px;
        overflow: hidden;
    }
    .full-border{
        //border-left-color: rgb(227 227 227 / 50%);
        border-right-color: var(--el-button-border-color);
    }
    .el-button{
        outline: none;
    }
    .operate-list{
        &.not-group{
            button,.el-dropdown{
                margin-left: 3px;
                &:first-child{
                    margin-left: 0;
                }
            }
        }
    }
}
</style>
