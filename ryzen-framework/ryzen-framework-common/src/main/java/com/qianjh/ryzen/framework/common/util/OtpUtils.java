package com.qianjh.ryzen.framework.common.util;

import java.util.concurrent.ThreadLocalRandom;

public final class OtpUtils {
    /**
     * 生成随机数字验证码
     *
     * @param length           验证码位数（如 6 表示6位）
     * @param allowLeadingZero 是否允许以0开头
     * @return 生成的验证码字符串
     */
    public static String generate(int length, boolean allowLeadingZero) {
        if (length <= 0) {
            throw new IllegalArgumentException("验证码位数必须大于0");
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder code = new StringBuilder(length);
        if (!allowLeadingZero) {
            code.append(random.nextInt(1, 10));
        }
        for (int i = code.length(); i < length; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    /**
     * 生成
     */
    public static String generate() {
        return generate(6, true);
    }

    /**
     * 缓存缓存Key
     *
     * @param oemId 租户ID
     * @param scene    场景
     * @param channel  渠道
     * @param address  地址
     * @return cache key
     */
    public static String buildCacheKey(Long oemId, String scene, String channel, String address) {
        String dataKey = Md5Utils.encrypt(String.format("%s:%s:%s", scene, channel, address));
        return String.format("otp:%s:%s", oemId, dataKey);
    }
}
