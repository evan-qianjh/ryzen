package com.qianjh.ryzen.service.impl;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.qianjh.ryzen.entity.AccountRole;
import com.qianjh.ryzen.entity.Permission;
import com.qianjh.ryzen.entity.Role;
import com.qianjh.ryzen.entity.RolePermission;
import com.qianjh.ryzen.mapper.AccountRoleMapper;
import com.qianjh.ryzen.service.AccountPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AccountPermissionServiceImpl implements AccountPermissionService {

    private final AccountRoleMapper accountRoleMapper;


    @Override
    public Set<String> getPermissions(Long oemId, Long accountId) {

        List<String> symbols = accountRoleMapper.selectJoinList(String.class, new MPJLambdaWrapper<AccountRole>()
                .select(Permission::getSymbol)
                .innerJoin(Role.class, Role::getId, AccountRole::getRoleId)
                .innerJoin(RolePermission.class, RolePermission::getRoleId, Role::getId)
                .innerJoin(Permission.class, Permission::getId, RolePermission::getPermissionId)
                //
                .eq(AccountRole::getOemId, oemId)
                .eq(AccountRole::getAccountId, accountId)
                .eq(Role::getEnabled, true)
                .eq(Permission::getEnabled, true)
        );

        return new HashSet<>(symbols);
    }
}
