package com.qianjh.ryzen.ims.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum OssDomain {
    /**
     * 租户账户
     */
    TENANT_ACCOUNT("tenant_account", OssTenantAccountCategory.values());

    private final String symbol;
    private final OssTenantAccountCategory[] categories;
}
