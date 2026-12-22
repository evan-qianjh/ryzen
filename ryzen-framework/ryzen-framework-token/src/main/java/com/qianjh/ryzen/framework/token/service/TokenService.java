package com.qianjh.ryzen.framework.token.service;


import com.qianjh.ryzen.framework.token.service.dto.AccessToken;
import com.qianjh.ryzen.framework.token.service.dto.RefreshToken;
import com.qianjh.ryzen.framework.token.service.dto.TokenPayload;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;

/**
 * @author QianJH
 */
public interface TokenService {

    /**
     * 创建刷新token
     *
     * @param oemId      OEM ID
     * @param subjectId  主体ID
     * @param accountId  账户ID
     * @param duration   有效时长
     * @param privateKey 私钥
     * @return 刷新token
     */
    RefreshToken generateRefreshToken(Long oemId, Long subjectId, Long accountId, String accountName, Duration duration, RSAPrivateKey privateKey);

    /**
     * 创建刷新token
     *
     * @param oemId       OEM ID
     * @param subjectId   主体ID
     * @param accountId   账户ID
     * @param accountName 账户名称
     * @param privateKey  私钥
     * @return 刷新token
     */
    RefreshToken generateRefreshToken(Long oemId, Long subjectId, Long accountId, String accountName, RSAPrivateKey privateKey);

    /**
     * 创建刷新Token
     *
     * @param subjectId   主体
     * @param accountId   账户ID
     * @param accountName 账户名称
     * @param privateKey  私钥
     * @return 刷新token
     */
    RefreshToken generateRefreshToken(Long subjectId, Long accountId, String accountName, RSAPrivateKey privateKey);

    /**
     * 创建访问token
     *
     * @param refreshToken 刷新token
     * @param duration     有效时长
     * @param privateKey   私钥
     * @return 访问token
     */
    AccessToken generateAccessToken(RefreshToken refreshToken, Duration duration, RSAPrivateKey privateKey);

    /**
     * 创建访问token
     *
     * @param refreshToken 刷新token
     * @param privateKey   私钥
     * @return 访问token
     */
    AccessToken generateAccessToken(RefreshToken refreshToken, RSAPrivateKey privateKey);

    /**
     * 解析token
     *
     * @param token     Token
     * @param publicKey 公钥
     * @return token结构
     */
    TokenPayload parseTokenPayload(String token, RSAPublicKey publicKey);
}
