package org.twiglau.lease.web.app.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.twiglau.lease.exception.LeaseException;
import org.twiglau.lease.result.Result;

/**
 * @author 朱俊伟
 * @since 2024/06/10 11:59
 */
@Slf4j
@RestControllerAdvice
public class GlobalRestControllerAdvice {

    @ExceptionHandler(value = {Exception.class})
    public Result<String> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail();
    }

    @ExceptionHandler(value = {LeaseException.class})
    public Result<String> handleLeaseException(LeaseException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }
}
