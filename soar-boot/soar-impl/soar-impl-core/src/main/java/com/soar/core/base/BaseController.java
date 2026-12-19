package com.soar.core.base;

import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.util.Convert;
import com.soar.util.SqlUtil;
import com.soar.util.StringUtils;
import com.github.pagehelper.PageHelper;
import com.soar.core.page.PageInfo;
import com.soar.core.page.PapeHelper;

import java.util.List;

public class BaseController {
    /**
     * 设置请求分页数据
     *
     * @return void
     * @author Tengyun Tech
     * @date 2024/2/29 11:02
     */
    protected void startPage() {
        startPage(PapeHelper.buildPageRequest(), true);
    }

    /**
     * 设置请求分页数据
     *
     * @param count 是否统计总数
     * @return void
     * @author Tengyun Tech
     * @date 2024/2/29 11:02
     */
    protected void startPage(boolean count) {
        startPage(PapeHelper.buildPageRequest(), count);
    }

    /**
     * 设置请求分页数据
     *
     * @param pageInfo 分页参数
     * @param count      是否统计总数
     * @return void
     * @author Tengyun Tech
     * @date 2024/2/29 11:02
     */
    protected void startPage(PageInfo pageInfo, boolean count) {
        startPage(pageInfo, null, count);
    }

    /**
     * 方法说明
     *
     * @param pageInfo 分页参数
     * @return void
     * @author Tengyun Tech
     * @date 2024/8/1 11:37
     */
    protected void startPage(PageInfo pageInfo) {
        startPage(pageInfo, null, true);
    }

    /**
     * 设置请求分页数据
     *
     * @param pageInfo 分页参数
     * @param pageNum    页码，从1开始
     * @param count      是否统计总数
     * @return void
     * @author Tengyun Tech
     * @date 2024/2/29 11:02
     */
    protected void startPage(PageInfo pageInfo, Integer pageNum, boolean count) {
        if (!StringUtils.isEmpty(pageInfo.getExportPageNum())) {
            //是调用的导出接口，为0的时候直接不分页
            if ("0".equals(pageInfo.getExportPageNum())) {
                return;
            } else {
                //2-4,表示从第2页到第4页，共3页，启始页不变，pageSize改为3*原pageSize
                String[] arr = pageInfo.getExportPageNum().split("-");
                if (arr.length > 0) {
                    //开始位置
                    pageNum = Convert.toInt(arr[0]);
                    if (arr.length > 1) {
                        //结束位置
                        int end = Convert.toInt(arr[1]);
                        pageInfo.setPageSize((end - pageNum + 1) * pageInfo.getPageSize());
                    }
                }
            }
        }
        if (pageNum == null || pageNum <= 0) {
            pageNum = pageInfo.getPageNum();
        }
        Integer pageSize = pageInfo.getPageSize();
        if (pageSize != null) {
            pageSize = Math.min(pageSize, 2000); //单页最大允许2000条数据
        }
        if (StringUtils.isNotNull(pageNum) && StringUtils.isNotNull(pageSize) && pageSize > 0 && StringUtils.isNotEmpty(pageInfo.getOrderBy())) {
            String orderBy = SqlUtil.escapeOrderBySql(pageInfo.getOrderBy());
            PageHelper.startPage(pageNum, pageSize, orderBy).setCount(count);
        } else if (StringUtils.isNotEmpty(pageInfo.getOrderBy())) {
            String orderBy = SqlUtil.escapeOrderBySql(pageInfo.getOrderBy());
            PageHelper.orderBy(orderBy);
        } else if (StringUtils.isNotNull(pageNum) && StringUtils.isNotNull(pageSize)) {
            PageHelper.startPage(pageNum, pageSize, count);
        }
    }

    /**
     * 响应请求分页数据
     */
    protected <E> TypedResult<TypedListData<E>> toList(List<E> list) {
        long total = (list == null || list.isEmpty()) ? 0 : new com.github.pagehelper.PageInfo<>(list).getTotal();
        return TypedResult.list(list, total);
    }

    /**
     * 响应返回结果
     *
     * @param result     是否成功
     * @param msgSuccess 成功消息
     * @param msgFailed  失败消息
     * @return 响应结果
     * @author apple
     * @date 2023/5/8 10:06
     */
    protected TypedResult<Void> toAjax(boolean result, String msgSuccess, String msgFailed) {
        return toAjax(result, null, msgSuccess, msgFailed);
    }

    /**
     * 响应返回结果
     *
     * @param result     是否成功
     * @param data       数据
     * @param msgSuccess 成功消息
     * @param msgFailed  失败消息
     * @return 响应结果
     * @author apple
     * @date 2023/9/14 09:38
     */
    protected <T> TypedResult<T> toAjax(boolean result, T data, String msgSuccess, String msgFailed) {
        return result ? success(msgSuccess, data) : TypedResult.error(msgFailed, data);
    }

    /**
     * 返回成功
     */
    protected TypedResult<Void> success() {
        return TypedResult.success((Void) null);
    }

    /**
     * 返回成功消息
     */
    protected <T> TypedResult<T> success(T data) {
        return TypedResult.success(data);
    }

    /**
     * 返回成功消息
     *
     * @param message
     * @param data
     * @return 响应结果
     * @author apple
     * @date 2023/5/8 10:07
     */
    protected <T> TypedResult<T> success(String message, T data) {
        return TypedResult.success(message, data);
    }

    /**
     * 返回失败消息
     */
    protected TypedResult<Void> error() {
        return TypedResult.error(ErrorCode.ERROR, ErrorCode.ERROR.getName(), null);
    }

    protected TypedResult<Void> error(String msg) {
        return error(ErrorCode.ERROR, msg);
    }

    protected TypedResult<Void> error(ErrorCode code) {
        return TypedResult.error(code, null, null);
    }

    /**
     * 返回错误码消息
     */
    protected TypedResult<Void> error(ErrorCode code, String message) {
        return TypedResult.error(code, message, null);
    }
}
