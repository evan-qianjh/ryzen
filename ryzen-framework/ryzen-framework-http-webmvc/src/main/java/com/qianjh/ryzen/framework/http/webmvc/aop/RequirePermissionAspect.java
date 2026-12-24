package com.qianjh.ryzen.framework.http.webmvc.aop;

import com.qianjh.ryzen.framework.common.exception.ForbiddenException;
import com.qianjh.ryzen.framework.http.annotation.RequirePermission;
import com.qianjh.ryzen.framework.http.service.CheckPermissionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Aspect
@Component
@RequiredArgsConstructor
public class RequirePermissionAspect {
    private final CheckPermissionService checkPermissionService;

    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder
                .currentRequestAttributes())
                .getRequest();

        String oemIdObj = request.getHeader("ga-oem-id"); // TODO
        Long oemId = StringUtils.isBlank(oemIdObj) ? null : Long.valueOf(oemIdObj);
        Long accountId = Long.parseLong(request.getHeader("ga-account-id")); // TODO

        String pathPrefix = requirePermission.pathPrefix();
        String[] symbols = requirePermission.symbol();

        // 判断权限
        boolean granted = switch (requirePermission.mode()) {
            case AND -> symbols.length > 0 && Arrays.stream(symbols)
                    .allMatch(symbol -> check(oemId, pathPrefix, accountId, symbol));
            case OR -> Arrays.stream(symbols)
                    .anyMatch(symbol -> check(oemId, pathPrefix, accountId, symbol));
        };

        if (!granted) {
            throw new ForbiddenException();
        }

        return joinPoint.proceed();
    }

    /**
     * 校验
     * @param oemId OEM
     * @param pathPrefix API路径
     * @param accountId 账户ID
     * @param symbol 权限标识
     * @return 是否有权限
     */
    private boolean check(Long oemId, String pathPrefix, Long accountId, String symbol) {
        if (oemId != null) {
            return checkPermissionService.hasOemPermission(pathPrefix, oemId, accountId, symbol);
        } else {
            return checkPermissionService.hasConsolePermission(pathPrefix, accountId, symbol);
        }
    }
}
