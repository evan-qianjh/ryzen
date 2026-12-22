package com.qianjh.ryzen.controller.manage.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qianjh.ryzen.controller.manage.app.dto.GetRolesResp;
import com.qianjh.ryzen.entity.Role;
import com.qianjh.ryzen.entity.RolePermission;
import com.qianjh.ryzen.framework.common.dto.Receipt;
import com.qianjh.ryzen.framework.common.header.GatewayHeaderManageApp;
import com.qianjh.ryzen.framework.common.util.DateTimeUtils;
import com.qianjh.ryzen.framework.common.util.IdUtils;
import com.qianjh.ryzen.framework.http.annotation.RequirePermission;
import com.qianjh.ryzen.framework.http.controller.manage._ManageAppController;
import com.qianjh.ryzen.framework.http.model.Resp;
import com.qianjh.ryzen.framework.http.model.RespMc;
import com.qianjh.ryzen.framework.http.webmvc.util.McUtils;
import com.qianjh.ryzen.service.RolePermissionService;
import com.qianjh.ryzen.service.RoleService;
import com.qianjh.ryzen.service.dto.PatchRoleReq;
import com.qianjh.ryzen.service.dto.PostRoleReq;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

import static com.qianjh.ryzen.framework.http.controller.manage._ManageAppController.PATH_PREFIX;

@Slf4j
@Tag(name = "角色")
@RestController
@RequestMapping(PATH_PREFIX)
@RequiredArgsConstructor
public class Role_ManageAppController extends _ManageAppController {

    private final RoleService roleService;
    private final RolePermissionService rolePermissionService;

    @RequirePermission(pathPrefix = PATH_PREFIX, symbol = PermissionSymbols.SYSTEM_ROLES__VIEW)
    @Operation(summary = "列表")
    @GetMapping("/roles")
    public Resp<List<GetRolesResp>> get(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                                        @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                                        //
                                        @RequestParam(required = false) String title,
                                        @RequestParam(required = false) Boolean enabled) {
        List<Role> entities = roleService.list(new LambdaQueryWrapper<Role>()
                .eq(Role::getOemId, oemId)
                .eq(StringUtils.isNotBlank(title), Role::getTitle, title)
                .eq(enabled != null, Role::getEnabled, enabled)
                .orderByAsc(Role::getId)
        );

        List<GetRolesResp> result = entities.stream()
                .map(e -> GetRolesResp.builder()
                        .id(IdUtils.toString(e.getId()))
                        .title(e.getTitle())
                        .enabled(e.getEnabled())
                        .createdTime(DateTimeUtils.getTime(e.getCreatedTime()))
                        .build()
                )
                .toList();

        return Resp.successOf(result);

    }

    @RequirePermission(pathPrefix = PATH_PREFIX, symbol = PermissionSymbols.SYSTEM_ROLES__ADD)
    @Operation(summary = "创建")
    @PostMapping("/role")
    public Resp<Receipt> post(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                              @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                              //
                              @RequestBody @Validated PostRoleReq body) {
        Role entity = roleService.getByUk(oemId, body.getTitle());
        if (entity != null) {
            return Resp.failure(McUtils.i18n(RespMc.TARGET_ALREADY_EXIST));
        }
        entity = roleService.create(oemId, body);

        // 创建角色-权限
        Set<Long> permissionIds = body.getPermissionIds();
        if (!CollectionUtils.isEmpty(permissionIds)) {
            for (Long permissionId : permissionIds) {
                rolePermissionService.createIfAbsent(oemId, entity.getId(), permissionId);
            }
        }

        return Resp.successOf(Receipt.build(entity.getId()));
    }

    @RequirePermission(pathPrefix = PATH_PREFIX, symbol = PermissionSymbols.SYSTEM_ROLES__EDIT)
    @Operation(summary = "修改")
    @PatchMapping("/role/{id}")
    public Resp<?> patch(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                         @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                         //
                         @PathVariable Long id,
                         @RequestBody @Validated PatchRoleReq body) {
        Role entity = roleService.getById(oemId, id);
        if (entity == null) {
            return Resp.failure(McUtils.i18n(RespMc.TARGET_NOT_EXIST));
        }
        boolean success = roleService.patch(oemId, id, body);

        // 修改权限
        Set<Long> permissionIds = body.getPermissionIds();
        if (permissionIds != null) {
            rolePermissionService.putPermissions(oemId, entity.getId(), permissionIds);
        }

        return success ? Resp.success() : Resp.failure();
    }

    @RequirePermission(pathPrefix = PATH_PREFIX, symbol = PermissionSymbols.SYSTEM_ROLES__DELETE)
    @Operation(summary = "删除")
    @DeleteMapping("/role/{id}")
    public Resp<?> delete(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                          @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                          //
                          @PathVariable Long id) {
        long rolePermissionsCount = rolePermissionService.count(new LambdaQueryWrapper<RolePermission>()
                .eq(RolePermission::getOemId, oemId)
                .eq(RolePermission::getRoleId, id)
        );
        if (rolePermissionsCount > 0) {
            return Resp.failure(McUtils.i18n(RespMc.RELATION_DATA_EXIST));
        }
        boolean success = roleService.delete(oemId, id);
        return success ? Resp.success() : Resp.failure();
    }
}
