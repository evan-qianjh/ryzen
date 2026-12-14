package com.qianjh.ryzen.core;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;

/**
 * 文件下载器
 */
@Component
public class FileDownloader {

    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    /**
     * 下载
     *
     * @param fileUrl 文件地址
     * @return 本地文件路径
     * @throws Exception 异常
     */
    public Path download(String fileUrl) throws Exception {
        URI uri = URI.create(fileUrl);

        if (!"https".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalArgumentException("文件 URL 必须使用 HTTPS");
        }

        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();

        HttpResponse<InputStream> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofInputStream()
        );

        if (response.statusCode() != 200) {
            response.body().close();
            throw new IOException("文件下载失败，HTTP 状态码：" + response.statusCode());
        }

        try (InputStream input = response.body()) {
            String contentType = response.headers()
                    .firstValue("Content-Type")
                    .orElse("");

            String suffix = resolveSuffix(contentType);

            Path file = Files.createTempFile("ryzen-ims-rpa-executor-", suffix);

            try (OutputStream output = Files.newOutputStream(file)) {
                byte[] buffer = new byte[8192];
                long total = 0;
                int length;

                while ((length = input.read(buffer)) != -1) {
                    total += length;

                    if (total > MAX_IMAGE_SIZE) {
                        throw new IOException("文件超过大小限制");
                    }

                    output.write(buffer, 0, length);
                }
            } catch (Exception e) {
                Files.deleteIfExists(file);
                throw e;
            }

            return file;
        }
    }

    /**
     * 解析后缀
     *
     * @param contentType 内容类型
     * @return 后缀
     */
    private String resolveSuffix(String contentType) {
        return switch (contentType.toLowerCase(Locale.ROOT).split(";")[0].trim()) {
            // 图片
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/gif" -> ".gif";
            case "image/webp" -> ".webp";

            // 视频
            case "video/mp4" -> ".mp4";
            case "video/mpeg" -> ".mpeg";
            case "video/quicktime" -> ".mov";
            case "video/webm" -> ".webm";
            case "video/x-msvideo" -> ".avi";
            case "video/x-matroska" -> ".mkv";
            case "video/3gpp" -> ".3gp";
            case "video/x-flv" -> ".flv";
            case "video/ogg" -> ".ogv";

            // 文档
            case "application/pdf" -> ".pdf";

            // 未知
            default -> throw new IllegalArgumentException(
                    "不支持的文件类型：" + contentType
            );
        };
    }
}