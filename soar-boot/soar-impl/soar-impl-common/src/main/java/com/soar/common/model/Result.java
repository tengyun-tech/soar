package com.soar.common.model;

import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@Schema(description = "响应实体")
public class Result {
    @Schema(description = "代码")
    private int code;
    @Schema(description = "消息")
    private String msg;
    @Schema(description = "数据")
    private Object data;

    public static Result success() {
        return success(null);
    }

    public static Result success(Object data) {
        return success("", data);
    }

    public static Result success(String msg, Object data) {
        return new Result().setCode(0).setData(data).setMsg(msg);
    }

    public static Result error() {
        return error("处理异常");
    }

    public static Result error(String msg) {
        return error(msg, null);
    }

    public static Result error(String msg, Object data) {
        return error(ErrorCode.ERROR, msg, data);
    }

    public static Result error(ErrorCode code) {
        return error(code, code.getName(), null);
    }

    public static Result error(ErrorCode code, String msg) {
        return error(code, msg, null);
    }

    public static Result error(ErrorCode code, String msg, Object data) {
        if (msg == null || "".equals(msg)) {
            msg = code.getName();
        }
        return error(code.getCode(), msg, data);
    }

    public static Result error(int code, String msg, Object data) {
        return new Result().setCode(code).setMsg(msg).setData(data);
    }

    /**
     * 异步执行中
     *
     * @param workId
     * @author Tengyun Tech
     * @date 2024/8/1 10:59
     */
    public static Result async(String workId) {
        JSONObject json = new JSONObject();
        json.put("fileName", "working");
        json.put("workId", workId);
        return Result.success(ErrorCode.SUCCESS.getName(), json);
    }

    public static <E> Result list(List<E> list) {
        ListData rspData = new ListData();
        rspData.setRows(list);
        if (list == null || list.isEmpty()) {
            rspData.setTotal(0);
        } else {
            rspData.setTotal(new PageInfo<>(list).getTotal());
        }
        return Result.success(rspData);
    }
}
