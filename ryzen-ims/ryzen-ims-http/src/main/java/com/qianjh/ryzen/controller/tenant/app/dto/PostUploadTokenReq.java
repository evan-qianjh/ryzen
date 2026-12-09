package com.qianjh.ryzen.controller.tenant.app.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostUploadTokenReq {
    /**
     * 类目
     * 示例：image
     */
    @NotNull
    private String category;

    /**
     * 文件名称，示例：
     * "Snipaste_2026-09-16_11-26-40.png"
     */
    @NotNull
    private String fileName;
}
