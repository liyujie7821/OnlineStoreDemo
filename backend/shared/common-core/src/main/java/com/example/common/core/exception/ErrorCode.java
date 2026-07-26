package com.example.common.core.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 通用错误码枚举。
 * <p>
 * 定义平台级常用错误码及其默认提示文案，供各业务模块统一引用。
 * </p>
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    /** 操作成功 */
    SUCCESS("SUCCESS", "ok"),

    /** 请求参数不合法或缺失 */
    BAD_REQUEST("BAD_REQUEST", "请求参数错误"),

    /** 余额不足以完成支付 */
    INSUFFICIENT_BALANCE("INSUFFICIENT_BALANCE", "余额不足"),

    /** 未登录或登录凭证已失效 */
    UNAUTHORIZED("UNAUTHORIZED", "未登录或登录已过期"),

    /** 已登录但无权访问目标资源 */
    FORBIDDEN("FORBIDDEN", "无权访问"),

    /** 请求的资源不存在 */
    NOT_FOUND("NOT_FOUND", "资源不存在"),

    /** 并发冲突，数据已被其他请求修改 */
    CONFLICT("CONFLICT", "数据已被修改，请重试"),

    /** 系统内部未知错误 */
    INTERNAL_ERROR("INTERNAL_ERROR", "系统繁忙，请稍后再试");

    /** 错误码字符串标识 */
    private final String code;

    /** 默认错误提示信息 */
    private final String message;
}
