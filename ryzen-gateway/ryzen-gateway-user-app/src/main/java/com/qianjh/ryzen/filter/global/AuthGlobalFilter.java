package com.qianjh.ryzen.filter.global;

import com.qianjh.ryzen.framework.common.header.GatewayHeaderUserApp;
import com.qianjh.ryzen.framework.common.util.Base64Utils;
import com.qianjh.ryzen.framework.gateway.filter.ForgedRequestGlobalFilter;
import com.qianjh.ryzen.framework.gateway.filter.HeaderAddClientIpGlobalFilter;
import com.qianjh.ryzen.framework.security.config.RsaProperties;
import com.qianjh.ryzen.framework.security.config.SecurityProperties;
import com.qianjh.ryzen.framework.security.service.RyzenTokenService;
import com.qianjh.ryzen.framework.token.service.TokenService;
import com.qianjh.ryzen.framework.token.service.dto.TokenPayload;
import com.qianjh.ryzen.framework.token.service.dto.TokenType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.PathContainer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.pattern.PathPatternParser;
import reactor.core.publisher.Mono;

import java.security.interfaces.RSAPublicKey;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @author QianJH
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    public static final Integer ORDER =
            Collections.max(
                    List.of(
                            ForgedRequestGlobalFilter.ORDER,
                            HeaderAddClientIpGlobalFilter.ORDER
                    )
            ) + 1;

    /**
     * 忽略路径
     */
    private static final List<String> IGNORE_PATHS = List.of(
            "/s/**" // 短链接
    );

    private final static Pattern AUTH_PATH_PATTERN = Pattern.compile("^/[a-zA-Z0-9_-]+/public/");
    public static final String HEADER_TOKEN_KEY = "Authorization";

    private final TokenService tokenService;
    private final RyzenTokenService ryzenTokenService;
    private final SecurityProperties securityProperties;


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        // oem
        HttpHeaders headers = request.getHeaders();
        String tokenStr = headers.getFirst(HEADER_TOKEN_KEY);
        String oemIdStr = headers.getFirst(GatewayHeaderUserApp.OEM_ID);
        Long oemId = Objects.nonNull(oemIdStr) ? Long.parseLong(oemIdStr) : null;

        //
        String path = request.getPath().value();

        // 忽略
        if (isIgnorePath(path)) {
            return chain.filter(exchange);
        }

        // 不符合这种格式的，需要验证token ： /{service}/public/xxx
        boolean authRequired = !AUTH_PATH_PATTERN.matcher(path).find();

        // 需要登录 & 未提供token
        if (authRequired && !StringUtils.hasText(tokenStr)) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return Mono.empty();
        }

        // 验证token
        RsaProperties properties = securityProperties.getToken();
        RSAPublicKey rsaPublicKey = ryzenTokenService.getPublicKey(properties);
        TokenPayload tokenPayload = tokenService.parseTokenPayload(tokenStr, rsaPublicKey);
        // 显式校验 token 类型：仅 accessToken 允许访问；旧版 token 无 tokenType，兼容放行
        if (Objects.nonNull(tokenPayload)
                && Objects.nonNull(tokenPayload.getTokenType())
                && tokenPayload.getTokenType() != TokenType.ACCESS) {
            tokenPayload = null;
        }
        if (authRequired && Objects.isNull(tokenPayload)) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return Mono.empty();
        }

        // header add
        ServerHttpRequest.Builder nextRequestBuilder = request.mutate();
        if (Objects.nonNull(oemId) && Objects.nonNull(tokenPayload)) {
            Long tokenOemId = Objects.nonNull(tokenPayload.getOemId()) ? Long.parseLong(tokenPayload.getOemId()) : null;
            if (!oemId.equals(tokenOemId)) {
                log.warn("发现跨域OEM的token ::: oemId={}, tokenOemId={}", oemId, tokenOemId);
                response.setStatusCode(HttpStatus.FORBIDDEN);
                return Mono.empty();
            }

            nextRequestBuilder.header(GatewayHeaderUserApp.ACCOUNT_ID, tokenPayload.getAccountId());

            // ACCOUNT_NAME 因为有中文乱码问题，这里需要base64.encode，下游需要base64.decode
            if (StringUtils.hasText(tokenPayload.getAccountName())) {
                String accountName = Base64Utils.encodeWithPrefix(tokenPayload.getAccountName());
                nextRequestBuilder.header(GatewayHeaderUserApp.ACCOUNT_NAME, accountName);
            }
        }
        // remove header
        nextRequestBuilder.headers(h -> h.remove(HEADER_TOKEN_KEY));

        return chain.filter(exchange.mutate().request(nextRequestBuilder.build()).build());
    }

    @Override
    public int getOrder() {
        return ORDER;
    }

    /**
     * 是需要忽略的path
     * @param path 路径
     * @return 是否
     */
    public boolean isIgnorePath(String path) {
        return IGNORE_PATHS.stream()
                .anyMatch(pattern ->
                        PathPatternParser.defaultInstance
                                .parse(pattern)
                                .matches(PathContainer.parsePath(path)));
    }
}