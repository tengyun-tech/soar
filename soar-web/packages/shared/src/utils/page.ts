import type {FlexiblePageResult, PageResult, SoarPageResult} from "../protocols";

export function getPagedItems<T>(data?: FlexiblePageResult<T> | null): T[] {
    if (Array.isArray(data)) {
        return data;
    }
    if (Array.isArray((data as PageResult<T> | undefined)?.rows)) {
        return (data as PageResult<T>).rows;
    }
    if (Array.isArray((data as SoarPageResult<T> | undefined)?.items)) {
        return (data as SoarPageResult<T>).items;
    }
    return [];
}

export function getPagedTotal<T>(data?: FlexiblePageResult<T> | null): number {
    if (Array.isArray(data)) {
        return data.length;
    }
    if (typeof (data as PageResult<T> | SoarPageResult<T> | undefined)?.total === "number") {
        return (data as PageResult<T> | SoarPageResult<T>).total;
    }
    return getPagedItems(data).length;
}
