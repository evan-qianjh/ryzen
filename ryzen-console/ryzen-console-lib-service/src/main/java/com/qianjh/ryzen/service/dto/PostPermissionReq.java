package com.qianjh.ryzen.service.dto;

import com.qianjh.ryzen.console.model.enums.PermissionType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostPermissionReq {

    private Long parentId;

    @NotNull
    private PermissionType type;

    @NotNull
    private String title;
    
    @NotNull
    private String symbol;

    private Boolean enabled;
}
