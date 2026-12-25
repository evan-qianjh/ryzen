package com.qianjh.ryzen.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.qianjh.ryzen.entity.Account;
import com.qianjh.ryzen.entity.AccountToken;
import com.qianjh.ryzen.framework.common.dto.ClientInfo;
import com.qianjh.ryzen.framework.common.util.DateTimeUtils;
import com.qianjh.ryzen.framework.common.util.LongUtils;
import com.qianjh.ryzen.framework.token.service.TokenService;
import com.qianjh.ryzen.framework.token.service.dto.AccessToken;
import com.qianjh.ryzen.framework.token.service.dto.RefreshToken;
import com.qianjh.ryzen.framework.token.service.dto.TokenPayload;
import com.qianjh.ryzen.framework.token.service.dto.TokenType;
import com.qianjh.ryzen.mapper.AccountTokenMapper;
import com.qianjh.ryzen.service.AccountTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountTokenServiceImpl extends ServiceImpl<AccountTokenMapper, AccountToken> implements AccountTokenService {
    private final TokenService tokenService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public AccountToken create(Account account, RefreshToken refreshToken, String clientInfo) {
        TokenPayload payload = refreshToken.getPayload();

        // 保存账户token(出于安全考虑，不能持久化jwt，避免泄露)
        AccountToken entity = AccountToken.builder()
                .oemId(account.getOemId())
                .accountId(account.getId())
                .clientInfo(clientInfo)
                .refreshTokenId(payload.getJti())
                .generatedTime(payload.getIat() == null ? null : DateTimeUtils.parseSecond(payload.getIat()))
                .expiredTime(payload.getExp() == null ? null : DateTimeUtils.parseSecond(payload.getExp()))
                .build();

        save(entity);

        return entity;
    }

    @Override
    public RefreshToken generateRefreshToken(Account account, RSAPrivateKey privateKey, ClientInfo clientInfo) {
        return tokenService.generateRefreshToken(account.getOemId(), null, account.getId(), account.getUsername(), privateKey);
    }

    @Override
    public AccessToken generateAccessToken(RefreshToken refreshToken, RSAPrivateKey privateKey, ClientInfo clientInfo) {
        return tokenService.generateAccessToken(refreshToken, privateKey);
    }

    @Override
    public RefreshToken parseRefreshToken(Long oemId, String token, RSAPublicKey publicKey) {
        TokenPayload payload = tokenService.parseTokenPayload(token, publicKey);
        if (payload == null) {
            return null;
        }
        // 显式校验 token 类型：仅 refreshToken 可用于刷新；旧版 token 无 tokenType，兼容放行
        if (payload.getTokenType() != null && payload.getTokenType() != TokenType.REFRESH) {
            return null;
        }
        if (!LongUtils.toString(oemId).equals(payload.getOemId())) {
            throw new IllegalArgumentException();
        }
        return RefreshToken.builder()
                .token(token)
                .payload(payload)
                .build();
    }
}
