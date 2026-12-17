package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.Permission;
import com.qianjh.ryzen.service.dto.PatchPermissionReq;
import com.qianjh.ryzen.service.dto.PostPermissionReq;

/**
 *
 * @author QianJH
 */
public interface PermissionService extends IService<Permission> {
//    Permission getById(Long oemId, Long tenantId, Long id);

    //    Permission getByUk(Long oemId, Long tenantId, String symbol);
    Permission getByUk(String symbol);

    //    Permission create(Long oemId, Long tenantId, PostPermissionReq body);
    Permission create(PostPermissionReq body);

    //    boolean patch(Long oemId, Long tenantId, Long id, PatchPermissionReq body);
    boolean patch(Long id, PatchPermissionReq body);
}
