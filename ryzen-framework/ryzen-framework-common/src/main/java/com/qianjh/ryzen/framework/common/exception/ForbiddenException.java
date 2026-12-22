package com.qianjh.ryzen.framework.common.exception;

/**
 * 已登录，但没有对应权限
 *
 * @author QianJH
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException() {
        super();
    }

    public ForbiddenException(Throwable throwable) {
        super(throwable);
    }
}
