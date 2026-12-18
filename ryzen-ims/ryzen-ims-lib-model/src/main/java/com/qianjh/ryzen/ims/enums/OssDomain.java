package com.qianjh.ryzen.ims.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;


@Getter
@AllArgsConstructor
public enum OssDomain {
    /**
     */
    MANAGE_ACCOUNT("manage_account", Arrays.stream(OssManageAccountCategory.values()).map(OssManageAccountCategory::getSymbol).collect(Collectors.toSet()));

    private final String symbol;
    private final Set<String> categories;
}
