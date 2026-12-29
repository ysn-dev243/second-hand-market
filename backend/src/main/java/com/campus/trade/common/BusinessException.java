package com.campus.trade.common;

import lombok.Getter;

/**
 * 业务异常：业务规则校验不通过时抛出，由全局异常处理器转成 {code:500, msg}
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(Result.BUSINESS_ERROR, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
