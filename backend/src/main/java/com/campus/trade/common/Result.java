package com.campus.trade.common;

import lombok.Data;

/**
 * 统一响应结构：{code, msg, data}
 * code = 200 表示成功，其余为业务/系统错误
 */
@Data
public class Result<T> {

    public static final int SUCCESS = 200;
    public static final int BUSINESS_ERROR = 500;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;

    private int code;
    private String msg;
    private T data;

    public static <T> Result<T> ok(T data) {
        Result<T> result = new Result<>();
        result.setCode(SUCCESS);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> fail(String msg) {
        return fail(BUSINESS_ERROR, msg);
    }

    public static <T> Result<T> fail(int code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}
