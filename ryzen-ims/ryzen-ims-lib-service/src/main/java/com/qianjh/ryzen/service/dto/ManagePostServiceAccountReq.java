package com.qianjh.ryzen.service.dto;


import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ManagePostServiceAccountReq(
        @NotNull
        Long accountId,
        String accountName,
        String remark,
        List<Long> matchTagIds
) {
}
