package com.qianjh.ryzen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.qianjh.ryzen.entity.Permission;
import com.qianjh.ryzen.mapper.PermissionMapper;
import com.qianjh.ryzen.service.PermissionService;
import com.qianjh.ryzen.service.dto.PatchPermissionReq;
import com.qianjh.ryzen.service.dto.PostPermissionReq;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Override
    public Permission getByUk(String symbol) {
        return getOne(new LambdaQueryWrapper<Permission>()
                .eq(Permission::getSymbol, symbol)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Permission create(PostPermissionReq body) {
        Permission entity = Permission.builder()
                .parentId(body.getParentId())
                .type(body.getType())
                .title(body.getTitle())
                .symbol(body.getSymbol())
                .enabled(body.getEnabled())
                .build();
        save(entity);
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean patch(Long id, PatchPermissionReq body) {
        return lambdaUpdate()
                .set(body.getParentId() != null, Permission::getParentId, body.getParentId())
                .set(body.getType() != null, Permission::getType, body.getType())
                .set(StringUtils.isNotBlank(body.getTitle()), Permission::getTitle, body.getTitle())
                .set(body.getEnabled() != null, Permission::getEnabled, body.getEnabled())
                //
                .eq(Permission::getId, id)
                .update();
    }
}
