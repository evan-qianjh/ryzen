package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.AccountRole;

import java.util.Set;

/**
 *
 * @author QianJH
 */
public interface AccountRoleService extends IService<AccountRole> {

    AccountRole getByUk(Long oemId, Long accountId, Long roleId);

    AccountRole create(Long oemId, Long accountId, Long roleId);

    AccountRole createIfAbsent(Long oemId, Long accountId, Long roleId);

    boolean removeById(Long oemId, Long id);

    void putRoles(Long oemId, Long accountId, Set<Long> targetRoleIds);
}
