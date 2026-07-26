package com.example.common.core.web;

import com.example.common.core.exception.BizException;
import com.example.common.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 * <p>
 * 统一拦截控制器层抛出的异常，将其转换为标准 {@link Result} 响应及合适的 HTTP 状态码。
 * 仅在 Spring Web 环境且存在 {@code RestControllerAdvice} 时生效。
 * </p>
 */
@Slf4j
@RestControllerAdvice
@ConditionalOnClass(name = "org.springframework.web.bind.annotation.RestControllerAdvice")
public class GlobalExceptionHandler {

    /**
     * 处理业务异常。
     *
     * @param ex 业务异常实例
     * @return 包含错误码与提示信息的 HTTP 响应
     */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<Result<Void>> handleBiz(BizException ex) {
        log.warn("业务异常: {} - {}", ex.getCode(), ex.getMessage());
        HttpStatus status = mapStatus(ex.getCode());
        return ResponseEntity.status(status).body(Result.fail(ex.getCode(), ex.getMessage()));
    }

    /**
     * 处理请求参数校验失败异常（如 {@code @Valid} 校验不通过）。
     *
     * @param ex 参数校验异常实例
     * @return HTTP 400 响应，携带首个字段的校验错误信息
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidation(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        // 优先取第一个字段错误信息，若无则使用通用提示
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail("VALIDATION_ERROR", message));
    }

    /**
     * 处理未被其他处理器捕获的兜底异常。
     *
     * @param ex 未知异常实例
     * @return HTTP 500 响应，对外隐藏具体异常细节
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleOther(Exception ex) {
        log.error("系统异常", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.fail("SYSTEM_ERROR", "系统繁忙，请稍后重试"));
    }

    /**
     * 根据业务错误码映射 HTTP 状态码。
     *
     * @param code 业务错误码
     * @return 对应的 HTTP 状态码
     */
    private HttpStatus mapStatus(String code) {
        if (code == null) {
            // 无错误码时按业务不可处理（422）返回
            return HttpStatus.UNPROCESSABLE_ENTITY;
        }
        // 按已知错误码精确映射，其余默认 422
        return switch (code) {
            case "BAD_REQUEST" -> HttpStatus.BAD_REQUEST;
            case "INSUFFICIENT_BALANCE" -> HttpStatus.UNPROCESSABLE_ENTITY;
            case "UNAUTHORIZED" -> HttpStatus.UNAUTHORIZED;
            case "FORBIDDEN" -> HttpStatus.FORBIDDEN;
            case "NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "CONFLICT" -> HttpStatus.CONFLICT;
            default -> HttpStatus.UNPROCESSABLE_ENTITY;
        };
    }
}
