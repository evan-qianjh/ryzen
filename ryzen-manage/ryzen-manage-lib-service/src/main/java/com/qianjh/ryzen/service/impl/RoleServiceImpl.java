package com.qianjh.ryzen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.qianjh.ryzen.entity.Role;
import com.qianjh.ryzen.mapper.RoleMapper;
import com.qianjh.ryzen.service.RoleService;
import com.qianjh.ryzen.service.dto.PatchRoleReq;
import com.qianjh.ryzen.service.dto.PostRoleReq;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {
    @Override
    public Role getById(Long oemId, Long id) {
        return getOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getId, id)
                .eq(Role::getOemId, oemId)
        );
    }

    @Override
    public Role getByUk(Long oemId, String title) {
        return getOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getOemId, oemId)
                .eq(Role::getTitle, title)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Role create(Long oemId, PostRoleReq body) {
        Role entity = Role.builder()
                .oemId(oemId)
                .title(body.getTitle())
                .enabled(body.getEnabled())
                .build();
        save(entity);
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean patch(Long oemId, Long id, PatchRoleReq body) {
        return lambdaUpdate()
                .set(body.getEnabled() != null, Role::getEnabled, body.getEnabled())
                .set(StringUtils.isNotBlank(body.getTitle()), Role::getTitle, body.getTitle())
                //
                .eq(Role::getOemId, oemId)

                .eq(Role::getId, id)
                .update();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean delete(Long oemId, Long id) {
        return remove(new LambdaQueryWrapper<Role>()
                .eq(Role::getOemId, oemId)
                .eq(Role::getId, id)
        );
    }
}
