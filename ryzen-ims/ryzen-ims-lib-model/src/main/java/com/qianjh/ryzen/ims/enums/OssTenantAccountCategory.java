package com.qianjh.ryzen.ims.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 聚合聊天的 OSS 存储类目
 */
@Getter
@AllArgsConstructor
public enum OssTenantAccountCategory {
    /**
     * 聚合聊天文件
     */
    IMS_FILE("ims_file"),

    ;
    private final String symbol;

}
