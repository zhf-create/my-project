package com.example.exception;

import com.example.pojo.Result;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.StringJoiner;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 处理业务异常（自定义异常）
    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e) {
        // 打印日志方便调试
        System.out.println("业务异常: " + e.getMessage());
        // 直接返回错误信息给客户端
        return Result.error(e.getMessage());
    }

    // 处理 @Valid 校验异常（针对 @RequestBody 参数）
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        StringJoiner joiner = new StringJoiner("；");
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            String message = fieldError.getDefaultMessage();
            joiner.add(message);
        }
        return Result.error(joiner.toString());
    }

    // 处理 @Pattern、@NotNull 等参数校验异常（针对 @RequestParam、@PathVariable 参数）
    @ExceptionHandler(ConstraintViolationException.class)
    public Result handleConstraintViolationException(ConstraintViolationException e) {
        StringJoiner joiner = new StringJoiner("；");
        for (ConstraintViolation<?> violation : e.getConstraintViolations()) {
            String fullMessage = violation.getMessage();
            if (fullMessage.contains(": ")) {
                fullMessage = fullMessage.substring(fullMessage.indexOf(": ") + 2);
            }
            joiner.add(fullMessage);
        }
        return Result.error(joiner.toString());
    }

    // 处理其他所有未捕获的异常
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        e.printStackTrace();
        return Result.error("系统繁忙，请稍后重试");
    }
}