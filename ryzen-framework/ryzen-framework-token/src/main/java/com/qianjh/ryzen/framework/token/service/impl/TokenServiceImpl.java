package com.qianjh.ryzen.framework.token.service.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.qianjh.ryzen.framework.common.exception.UnauthorizedException;
import com.qianjh.ryzen.framework.common.util.GsonUtils;
import com.qianjh.ryzen.framework.common.util.IdUtils;
import com.qianjh.ryzen.framework.token.config.JwtConfig;
import com.qianjh.ryzen.framework.token.service.TokenService;
import com.qianjh.ryzen.framework.token.service.dto.AccessToken;
import com.qianjh.ryzen.framework.token.service.dto.RefreshToken;
import com.qianjh.ryzen.framework.token.service.dto.TokenPayload;
import com.qianjh.ryzen.framework.token.service.dto.TokenType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.nio.charset.StandardCharsets;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;

/**
 * @author QianJH
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {
    private final static String SUBSTRING_PREFIX = "Bearer ";
    private final JwtConfig jwtConfig;

    @Override
    public RefreshToken generateRefreshToken(Long oemId, Long subjectId, Long accountId, String accountName,
                                             Duration duration, RSAPrivateKey privateKey) {
        long generatedTime = System.currentTimeMillis();
        long expiresTime = generatedTime + duration.toMillis();

        TokenPayload payload = buildPayload(IdUtils.toString(oemId), IdUtils.toString(subjectId),
                IdUtils.toString(accountId), accountName, TokenType.REFRESH, generatedTime, expiresTime);

        return RefreshToken.builder()
                .token(signToken(payload, generatedTime, expiresTime, privateKey))
                .payload(payload)
                .build();
    }

    @Override
    public RefreshToken generateRefreshToken(Long oemId, Long subjectId, Long accountId, String accountName, RSAPrivateKey privateKey) {
        Duration duration = Duration.ofDays(jwtConfig.getRefreshTokenDurationOfDays());
        return generateRefreshToken(oemId, subjectId, accountId, accountName, duration, privateKey);
    }

    @Override
    public RefreshToken generateRefreshToken(Long subjectId, Long accountId, String accountName, RSAPrivateKey privateKey) {
        Duration duration = Duration.ofDays(jwtConfig.getRefreshTokenDurationOfDays());
        return generateRefreshToken(null, subjectId, accountId, accountName, duration, privateKey);
    }

    @Override
    public AccessToken generateAccessToken(RefreshToken refreshToken, Duration duration, RSAPrivateKey privateKey) {
        Assert.notNull(refreshToken, IllegalArgumentException.class.getSimpleName());

        TokenPayload tokenPayload = refreshToken.getPayload();
        if (tokenPayload.getExp() == null || tokenPayload.getExp() * 1000 < System.currentTimeMillis()) {
            throw new UnauthorizedException();
        }

        long generatedTime = System.currentTimeMillis();
        long expiresTime = generatedTime + duration.toMillis();

        TokenPayload payload = buildPayload(tokenPayload.getOemId(), tokenPayload.getSubjectId(),
                tokenPayload.getAccountId(), tokenPayload.getAccountName(), TokenType.ACCESS, generatedTime, expiresTime);

        return AccessToken.builder()
                .token(signToken(payload, generatedTime, expiresTime, privateKey))
                .payload(payload)
                .build();
    }

    @Override
    public AccessToken generateAccessToken(RefreshToken refreshToken, RSAPrivateKey privateKey) {
        Duration duration = Duration.ofMinutes(jwtConfig.getAccessTokenDurationOfMinutes());
        return generateAccessToken(refreshToken, duration, privateKey);
    }

    @Override
    public TokenPayload parseTokenPayload(String token, RSAPublicKey publicKey) {
        if (StringUtils.isBlank(token)) {
            return null;
        }
        if (token.startsWith(SUBSTRING_PREFIX)) {
            token = token.substring(SUBSTRING_PREFIX.length());
        }

        Algorithm algorithm = Algorithm.RSA256(publicKey);
        JWTVerifier jwtVerifier = JWT.require(algorithm).build();
        // 验证
        DecodedJWT jwt;
        try {
            jwt = jwtVerifier.verify(token);
        } catch (JWTVerificationException e) {
            log.debug("jwt验证失败 ::: e={}", e.getMessage());
            return null;
        }

        return convertPayload(jwt);
    }

    /**
     * 构建 TokenPayload
     */
    private TokenPayload buildPayload(String oemId, String subjectId, String accountId, String accountName,
                                      TokenType tokenType, long generatedTime, long expiresTime) {
        return TokenPayload.builder()
                // JWT 标准 claim 为秒级
                .jti(IdUtils.generateUUID())
                .iat(generatedTime / 1000)
                .exp(expiresTime / 1000)
                // extra
                .oemId(oemId)
                .subjectId(subjectId)
                .accountId(accountId)
                .accountName(accountName)
                .tokenType(tokenType)
                .build();
    }

    /**
     * 签发 Token，jti、iat、exp 使用标准 JWT claim
     */
    private String signToken(TokenPayload payload, long generatedTime, long expiresTime, RSAPrivateKey privateKey) {
        JWTCreator.Builder builder = JWT.create()
                .withJWTId(payload.getJti())
                .withIssuedAt(new Date(generatedTime))
                .withExpiresAt(new Date(expiresTime));
        if (payload.getTokenType() != null) {
            builder.withClaim("tokenType", payload.getTokenType().name());
        }
        if (payload.getOemId() != null) {
            builder.withClaim("oemId", payload.getOemId());
        }
        if (payload.getSubjectId() != null) {
            builder.withClaim("subjectId", payload.getSubjectId());
        }
        if (payload.getAccountId() != null) {
            builder.withClaim("accountId", payload.getAccountId());
        }
        if (payload.getAccountName() != null) {
            builder.withClaim("accountName", payload.getAccountName());
        }
        return builder.sign(Algorithm.RSA256(privateKey));
    }

    /**
     * 将 JWT claims 通过 Gson 反序列化为 TokenPayload
     * 兼容旧版 Token（无 jti/iat，id 对应 jti，generatedTime/expiresTime 为毫秒时间戳）
     */
    private TokenPayload convertPayload(DecodedJWT jwt) {
        String payloadJson = new String(Base64.getUrlDecoder().decode(jwt.getPayload()), StandardCharsets.UTF_8);
        JsonObject claims = JsonParser.parseString(payloadJson).getAsJsonObject();

        // 兼容旧版 token：id -> jti
        if (!claims.has("jti") && claims.has("id")) {
            claims.add("jti", claims.get("id"));
        }
        // 兼容旧版 token：generatedTime（毫秒） -> iat（秒）
        if (!claims.has("iat") && claims.has("generatedTime") && claims.get("generatedTime").isJsonPrimitive()) {
            claims.addProperty("iat", claims.get("generatedTime").getAsLong() / 1000);
        }
        // 兼容旧版 token：expiresTime（毫秒） -> exp（秒）
        if (!claims.has("exp") && claims.has("expiresTime") && claims.get("expiresTime").isJsonPrimitive()) {
            claims.addProperty("exp", claims.get("expiresTime").getAsLong() / 1000);
        }

        return GsonUtils.GSON.fromJson(claims, TokenPayload.class);
    }
}
