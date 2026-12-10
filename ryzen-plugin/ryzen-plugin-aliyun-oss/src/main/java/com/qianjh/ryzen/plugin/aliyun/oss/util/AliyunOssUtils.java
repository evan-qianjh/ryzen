package com.qianjh.ryzen.plugin.aliyun.oss.util;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author QianJH
 */
@Slf4j
public final class AliyunOssUtils {

    private static final Gson GSON = new Gson();
    private final static String ALGORITHM = "HmacSHA1";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

    /**
     * OSS 表单允许上传的最大字节数。
     */
    private static final long MAX_UPLOAD_BYTES = 1000L * 1024 * 1024;

    /**
     * 构建策略
     *
     * @param bucketName bucket
     * @param objectKey  objectKey
     * @return 策略
     */
    public static String buildPolicy(String bucketName, String objectKey) {
        if (bucketName == null || bucketName.isBlank()) {
            throw new IllegalArgumentException("bucketName is NULL");
        }
        if (objectKey == null || objectKey.isBlank()) {
            throw new IllegalArgumentException("objectKey is NULL");
        }

        LocalDateTime dateTime = LocalDateTime.now().plusHours(1);
        String expiration = dateTime.format(TIME_FORMAT);

        Map<String, Object> map = new HashMap<>();
        map.put("expiration", expiration);

        map.put("conditions", new Object[]{
                // size
                new Object[]{"content-length-range", 0, MAX_UPLOAD_BYTES},
                // key
                Map.of(
                        "bucket", bucketName,
                        "key", objectKey
                )
        });

        String policy = GSON.toJson(map);
        byte[] policyBytes = policy.getBytes(StandardCharsets.UTF_8);
        String base64Policy = Base64.getEncoder().encodeToString(policyBytes);

        log.debug("getPolicy ::: base64Policy={}, policy={}", base64Policy, policy);
        return base64Policy;
    }

    /**
     * 生成签名
     *
     * @param secret       密钥
     * @param base64Policy 策略
     * @return 签名
     */
    public static String buildSignature(String secret, String base64Policy) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);

            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    ALGORITHM
            );

            mac.init(secretKeySpec);

            byte[] hmacBytes = mac.doFinal(
                    base64Policy.getBytes(StandardCharsets.UTF_8)
            );

            String signature = Base64.getEncoder().encodeToString(hmacBytes);
            log.debug("getSignature ::: signature={}, policy={}", signature, base64Policy);
            return signature;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("OSS 签名生成失败", e);
        }
    }
}
