package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.Role;
import com.qianjh.ryzen.service.dto.PatchRoleReq;
import com.qianjh.ryzen.service.dto.PostRoleReq;

/**
 *
 * @author QianJH
 */
public interface RoleService extends IService<Role> {
    Role getById(Long oemId, Long id);

    Role getByUk(Long oemId, String title);

    Role create(Long oemId, PostRoleReq body);

    boolean patch(Long oemId, Long id, PatchRoleReq body);

    boolean delete(Long oemId, Long id);
}
