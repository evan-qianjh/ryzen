package com.qianjh.ryzen.framework.http.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {
    /**
     * api前缀，例如:
     *  /console/app
     *  /manage/app
     *  /user/app
     * @return 前缀
     */
    String pathPrefix();

    /**
     * 权限标识
     */
    String[] symbol();

    /**
     * 多个权限的匹配模式
     * AND：必须拥有全部权限
     * OR：拥有其中一个即可
     */
    MatchMode mode() default MatchMode.AND;

    enum MatchMode {
        AND,
        OR
    }
}
