package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.RolePermission;

import java.util.Set;

/**
 *
 * @author QianJH
 */
public interface RolePermissionService extends IService<RolePermission> {

    RolePermission getByUk(Long roleId, Long permissionId);

    RolePermission create(Long roleId, Long permissionId);

    RolePermission createIfAbsent(Long roleId, Long permissionId);

    void putPermissions(Long roleId, Set<Long> targetPermissionIds);
}
