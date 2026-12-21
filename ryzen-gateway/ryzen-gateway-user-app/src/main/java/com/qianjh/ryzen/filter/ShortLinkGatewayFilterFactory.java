package com.qianjh.ryzen.filter;

import com.qianjh.ryzen.framework.common.header.GatewayHeaderUserApp;
import com.qianjh.ryzen.service.ShortLinkService;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 短链接
 */
@Slf4j
@Component
public class ShortLinkGatewayFilterFactory extends AbstractGatewayFilterFactory<ShortLinkGatewayFilterFactory.Config> {

    @Getter
    @Setter
    public static class Config {
        /**
         * 短码不存在时的默认跳转地址
         */
        private String defaultUrl;
    }

    private static final String PREFIX = "/s/";
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Za-z0-9]{4,32}$");

    private final ShortLinkService shortLinkService;

    public ShortLinkGatewayFilterFactory(ShortLinkService shortLinkService) {
        super(Config.class);
        this.shortLinkService = shortLinkService;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            HttpHeaders headers = request.getHeaders();

            // oem
            String oemIdStr = headers.getFirst(GatewayHeaderUserApp.OEM_ID);
            Long oemId = Objects.nonNull(oemIdStr) ? Long.parseLong(oemIdStr) : null;

            // path
            String path = request.getURI().getRawPath();

            // 提取短码
            if (!path.startsWith(PREFIX)) {
                return chain.filter(exchange);
            }

            String code = path.substring(PREFIX.length());
            if (!CODE_PATTERN.matcher(code).matches()) {
                return notFound(exchange);
            }

            // 只允许 GET / HEAD
            HttpMethod method = exchange.getRequest().getMethod();
            if (!HttpMethod.GET.equals(method) && !HttpMethod.HEAD.equals(method)) {
                exchange.getResponse().setStatusCode(HttpStatus.METHOD_NOT_ALLOWED);
                return exchange.getResponse().setComplete();
            }

            return shortLinkService.getRedirectUrl(oemId, code)
                    .flatMap(targetUrl -> redirect(exchange, targetUrl))
                    .switchIfEmpty(Mono.defer(() -> {
                        String defaultUrl = config.getDefaultUrl();
                        // 默认地址
                        if (StringUtils.hasText(defaultUrl)) {
                            return redirect(exchange, defaultUrl);
                        }
                        return notFound(exchange);
                    }))
                    .onErrorResume(ex -> {
                        log.error(
                                "Short link redirect failed, code: {}",
                                code, ex);

                        exchange.getResponse().setStatusCode(
                                HttpStatus.INTERNAL_SERVER_ERROR);

                        return exchange.getResponse().setComplete();
                    });
        };
    }

    private Mono<Void> redirect(ServerWebExchange exchange,
                                String targetUrl) {
        try {
            URI uri = URI.create(targetUrl);

            if (uri.getHost() == null
                    || !("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))) {
                return notFound(exchange);
            }

            var response = exchange.getResponse();

            response.setStatusCode(HttpStatus.FOUND);
            response.getHeaders().setLocation(uri);
            response.getHeaders().setCacheControl("no-store");

            return response.setComplete();

        } catch (Exception ex) {
            log.error("Invalid redirect URL: {}", targetUrl, ex);
            return notFound(exchange);
        }
    }

    private Mono<Void> notFound(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.NOT_FOUND);
        return exchange.getResponse().setComplete();
    }
}
