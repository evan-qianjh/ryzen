package com.qianjh.ryzen.controller.manage.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class GetRolePermissionsResp {
    private String id;
    private String permissionId;
}
