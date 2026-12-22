package com.qianjh.ryzen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.qianjh.ryzen.entity.Account;
import com.qianjh.ryzen.framework.common.dto.ClientInfo;
import com.qianjh.ryzen.mapper.AccountMapper;
import com.qianjh.ryzen.service.AccountSecretService;
import com.qianjh.ryzen.service.AccountService;
import com.qianjh.ryzen.service.dto.PatchAccountReq;
import com.qianjh.ryzen.service.dto.PostAccountReq;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 *
 * @author QianJH
 */
@Service
@RequiredArgsConstructor
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {

    private final AccountSecretService accountSecretService;

    @Override
    public Account create(PostAccountReq body) {
        Account entity = Account.builder()
                .username(body.getUsername())
                .nickname(body.getNickname())
                .email(body.getEmail())
                .enabled(body.getEnabled())
                .administrator(false)
                .createdTime(LocalDateTime.now())
                .build();
        save(entity);
        return entity;
    }

    @Override
    public Account getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<Account>()
                .eq(Account::getUsername, username)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Account passwordLogin(ClientInfo clientInfo, String username, String password, Integer totp) {
        Account account = getByUsername(username);
        if (Objects.isNull(account)) {
            return null;
        }

        // todo 根据场景判断totp是否必填

        // 验证密码
        boolean verify = accountSecretService.validLoginPassword(account, password, totp);

        return verify ? account : null;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean patch(Long id, PatchAccountReq body) {
        return lambdaUpdate()
                .set(StringUtils.isNotBlank(body.nickname()), Account::getNickname, body.nickname())
                .set(StringUtils.isNotBlank(body.username()), Account::getUsername, body.username())
                .set(body.enabled() != null, Account::getEnabled, body.enabled())
                //
                .eq(Account::getId, id)
                .update();
    }
}
