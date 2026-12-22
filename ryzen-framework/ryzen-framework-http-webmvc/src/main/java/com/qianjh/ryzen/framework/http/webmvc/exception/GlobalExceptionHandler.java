package com.qianjh.ryzen.framework.http.webmvc.exception;

import com.qianjh.ryzen.framework.common.exception.BusinessException;
import com.qianjh.ryzen.framework.common.exception.ForbiddenException;
import com.qianjh.ryzen.framework.common.exception.UnauthorizedException;
import com.qianjh.ryzen.framework.http.model.Resp;
import com.qianjh.ryzen.framework.http.model.RespMc;
import com.qianjh.ryzen.framework.http.webmvc.util.McUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Enumeration;
import java.util.List;

/**
 * @author QianJH
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /* ------------------------------------- 400 ------------------------------------- */

    // 401
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Resp<?>> unauthorizedException(UnauthorizedException ex) {
        Resp<?> resp = Resp.failure(HttpStatus.UNAUTHORIZED.name());
        return new ResponseEntity<>(resp, HttpStatus.UNAUTHORIZED);
    }

    // 403
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Resp<?>> forbiddenException(ForbiddenException ex) {
        Resp<?> resp = Resp.failure(HttpStatus.FORBIDDEN.name());
        return new ResponseEntity<>(resp, HttpStatus.FORBIDDEN);
    }

    // 404
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Resp<?>> httpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {
        Resp<?> resp = Resp.failure(HttpStatus.NOT_FOUND.name());
        return new ResponseEntity<>(resp, HttpStatus.NOT_FOUND);
    }

    // 405
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Resp<?>> httpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        log.warn("请求方法不支持 ::: method={}, uri={}, supported={}",
                request.getMethod(), request.getRequestURI(), ex.getSupportedHttpMethods());
        Resp<?> resp = Resp.failure(HttpStatus.METHOD_NOT_ALLOWED.name());
        return new ResponseEntity<>(resp, HttpStatus.METHOD_NOT_ALLOWED);
    }

    /* ------------------------------------- 200 ------------------------------------- */

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Resp<?>> business(BusinessException ex) {
//        log.error(ex.getMessage(), ex);
        Resp<?> resp = Resp.failure(ex.getMc(), ex.getMa());
        return new ResponseEntity<>(resp, HttpStatus.OK);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Resp<?>> illegalArgumentException(IllegalArgumentException ex) {
        log.error(ex.getMessage(), ex);
        Resp<?> resp = Resp.failure(ex.getMessage(), null);
        return new ResponseEntity<>(resp, HttpStatus.OK);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<Resp<?>> missingRequestHeaderException(MissingRequestHeaderException ex, HttpServletRequest request) {
        log.error(ex.getMessage(), ex);

        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            String value = request.getHeader(name);
            log.error("key={}, value={}", name, value);
        }

        Resp<?> resp = Resp.failure(McUtils.i18n(RespMc.MISSING_HEADER));
        return new ResponseEntity<>(resp, HttpStatus.OK);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Resp<?>> missingServletRequestParameterException(MissingServletRequestParameterException ex, HttpServletRequest request) {
        Resp<?> resp = Resp.failure(McUtils.i18n(RespMc.MISSING_ARGUMENT));
        return new ResponseEntity<>(resp, HttpStatus.OK);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Resp<?>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        String message = fieldErrors.stream()
                .map(entity -> String.format("%s%s", entity.getField(), entity.getDefaultMessage()))
                .findFirst().orElse(null);

        Resp<?> resp = Resp.failure(message, null);
        return new ResponseEntity<>(resp, HttpStatus.OK);
    }

    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<Resp<?>> unsupportedOperationException(UnsupportedOperationException ex) {
        log.error(ex.getMessage(), ex);
        Resp<?> resp = Resp.failure(ex.getMessage(), null);
        return new ResponseEntity<>(resp, HttpStatus.OK);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Resp<?>> noResourceFoundException(NoResourceFoundException ex) {
        log.error(ex.getMessage(), ex);
        Resp<?> resp = Resp.failure(ex.getMessage(), null);
        return new ResponseEntity<>(resp, HttpStatus.OK);
    }

    /* ------------------------------------- 500 ------------------------------------- */

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Resp<?>> exception(Exception ex) {
        log.error("exception", ex);
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
