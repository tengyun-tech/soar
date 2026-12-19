import type {ColumnStyle} from "element-plus";

export interface DataTableColumnType {
    prop?: string;
    label?: string;
    order?: "descending" | "desc" | "ascending" | "asc";
    align?: "left" | "center" | "right";
    sortable?: boolean | string;
    show?: boolean;
    showOverflowTooltip?: boolean;
    minWidth?: number;
    width?: string | number;
    render?: (createElement: any, context: any) => void;
    formatter?: (row: any, column: any) => string;
    type?: string;
    /**
     * 是否自动合并行
     */
    autoSpan?: boolean;
    /**
     * 是否驼峰风格
     */
    isCamelStyle?: boolean;
    /**
     * 是否渲染html
     */
    useHtml?: boolean;
    tooltipcontent?: any;
    showTooltip?: boolean;
    fixed?: boolean | "left" | "right";
    dictType?: string;
}

export interface SpanMethodProps {
    row: any;
    column: any;
    rowIndex: number;
    columnIndex: number;
}

export interface DataTableOptionsType {
    stripe?: boolean;
    loading?: boolean;
    highlightCurrentRow?: boolean;
    multipleSelect?: boolean;
    defaultSort?: {
        prop: string;
        order: "descending" | "desc" | "ascending" | "asc";
    };
    border?: boolean;
    rowClassName?: string;
    rowStyle?: ColumnStyle<any> | undefined;
    type?: string;
    toolbartype?: string;
    height?: number;
    headercelltextAlign?: string;
    cellAlign?: string;
    canFetch?: boolean;
    pageSize?: number;
    /**
     * 是否在翻页之后，自动保留选中的状态
     */
    reserveSelection?: boolean;
    showHeader?: boolean;
}

export interface DataTablePaginationType {
    pageNum: number;
    pageSize: number;
    pageArray: number[];
    total: number;
    isAsc?: string;
    orderByColumn?: string;
    isCamelStyle?: boolean;
    show?: boolean;
}
