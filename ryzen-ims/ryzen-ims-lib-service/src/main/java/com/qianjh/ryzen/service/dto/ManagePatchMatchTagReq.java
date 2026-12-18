package com.qianjh.ryzen.service.dto;


import com.qianjh.ryzen.ims.enums.MatchTagStatus;

public record ManagePatchMatchTagReq(
        String group,
        MatchTagStatus status
) {
}
