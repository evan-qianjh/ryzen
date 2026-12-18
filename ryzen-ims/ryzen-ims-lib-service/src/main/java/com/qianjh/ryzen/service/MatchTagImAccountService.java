package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.ImAccount;
import com.qianjh.ryzen.entity.MatchTag;
import com.qianjh.ryzen.entity.MatchTagImAccount;
import com.qianjh.ryzen.framework.common.dto.Operator;
import com.qianjh.ryzen.service.dto.MatchTagImAccountWithMatchTagView;

import java.util.List;
import java.util.Map;

public interface MatchTagImAccountService extends IService<MatchTagImAccount> {
    MatchTagImAccount getById(Long oemId, Long id);

    MatchTagImAccount getByUk(Long oemId, Long matchTagId, Long imAccountId);

    List<MatchTagImAccountWithMatchTagView> getByImAccountWithMatchTag(Long oemId, Long imAccountId);

    List<MatchTagImAccount> listByImAccount(Long oemId, Long imAccountId);

    List<MatchTagImAccount> listByImAccounts(Long oemId, List<Long> imAccountIds);

    Map<Long, List<MatchTagImAccount>> groupByImAccounts(Long oemId, List<Long> imAccountIds);

    MatchTagImAccount create(MatchTag matchTag, ImAccount imAccount, Operator operator);

    MatchTagImAccount createIfAbsent(MatchTag matchTag, ImAccount imAccount, Operator operator);

    boolean delete(MatchTagImAccount entity, Operator operator);
}
