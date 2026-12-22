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
    Role getByUk(String title);

    Role create(PostRoleReq body);

    boolean patch(Long id, PatchRoleReq body);
}
