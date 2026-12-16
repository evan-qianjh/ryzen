package com.qianjh.ryzen.framework.common.util;

import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 网关请求头工具
 */
public final class Base64Utils {

    public static final String PREFIX = "BASE64:";

    /**
     * 编码
     *
     * @param value 参数值
     * @return 结果
     */
    public static String encodeWithPrefix(String value) {
        if (StringUtils.isBlank(value)) {
            return value;
        }
        return PREFIX + Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 解码
     *
     * @param value 参数值
     * @return 结果
     */
    public static String decodeWithPrefix(String value) {
        if (StringUtils.isBlank(value) || !value.startsWith(PREFIX)) {
            return value;
        }
        return new String(
                Base64.getUrlDecoder().decode(value.substring(PREFIX.length())),
                StandardCharsets.UTF_8
        );
    }
}
