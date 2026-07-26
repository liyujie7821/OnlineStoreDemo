package com.example.common.core.exception;

import lombok.Getter;

/**
 * 业务异常。
 * <p>
 * 用于表示可预期的业务规则违反或业务流程中断，通常由 {@link com.example.common.core.web.GlobalExceptionHandler}
 * 捕获并转换为统一的 HTTP 响应。
 * </p>
 */
@Getter
public class BizException extends RuntimeException {

    /** 业务错误码，用于区分异常类型并映射 HTTP 状态码 */
    private final String code;

    /**
     * 构造业务异常。
     *
     * @param code    业务错误码
     * @param message 异常描述信息
     */
    public BizException(String code, String message) {
        super(message);
        this.code = code;
    }
}
