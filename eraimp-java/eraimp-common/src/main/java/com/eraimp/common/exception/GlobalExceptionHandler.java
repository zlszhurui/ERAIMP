package com.eraimp.common.exception;

import java.util.stream.Collectors;

import com.eraimp.common.result.R;
import com.eraimp.common.result.ResultCode;

import lombok.extern.slf4j.Slf4j;

import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * 处理业务异常
   */
  @ExceptionHandler(BusinessException.class)
  public R<Void> handleBusinessException(BusinessException e) {
    log.warn("业务异常: code={}, msg={}", e.getCode(), e.getMessage());
    return R.fail(e.getCode(), e.getMessage());
  }

  /**
   * 处理参数校验异常（@RequestBody）
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public R<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
    String message = e.getBindingResult().getFieldErrors().stream()
        .map(FieldError::getDefaultMessage)
        .collect(Collectors.joining("; "));
    log.warn("参数校验失败: {}", message);
    return R.fail(ResultCode.BAD_REQUEST, message);
  }

  /**
   * 处理参数绑定异常
   */
  @ExceptionHandler(BindException.class)
  public R<Void> handleBindException(BindException e) {
    String message = e.getBindingResult().getFieldErrors().stream()
        .map(FieldError::getDefaultMessage)
        .collect(Collectors.joining("; "));
    log.warn("参数绑定失败: {}", message);
    return R.fail(ResultCode.BAD_REQUEST, message);
  }

  /**
   * 处理其他未知异常
   */
  @ExceptionHandler(Exception.class)
  public R<Void> handleException(Exception e) {
    log.error("系统异常: ", e);
    return R.fail(ResultCode.INTERNAL_ERROR, "系统内部错误，请稍后重试");
  }
}
