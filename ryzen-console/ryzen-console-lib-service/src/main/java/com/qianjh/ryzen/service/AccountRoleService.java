package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.AccountRole;

import java.util.Set;

/**
 *
 * @author QianJH
 */
public interface AccountRoleService extends IService<AccountRole> {

    AccountRole getByUk(Long accountId, Long roleId);

    AccountRole create(Long accountId, Long roleId);

    AccountRole createIfAbsent(Long accountId, Long roleId);

    void putRoles(Long accountId, Set<Long> targetRoleIds);
}
