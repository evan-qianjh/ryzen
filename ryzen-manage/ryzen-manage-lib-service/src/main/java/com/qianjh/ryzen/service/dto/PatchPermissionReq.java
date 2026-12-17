package com.qianjh.ryzen.service.dto;

import com.qianjh.ryzen.framework.common.dict.PermissionType;
import lombok.Data;

@Data
public class PatchPermissionReq {

    private Long parentId;

    private PermissionType type;

    private String title;

    private Boolean enabled;
}
