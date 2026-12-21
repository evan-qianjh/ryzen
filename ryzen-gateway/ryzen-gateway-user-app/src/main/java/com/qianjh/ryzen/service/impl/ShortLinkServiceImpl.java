package com.qianjh.ryzen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.qianjh.ryzen.entity.ShortLink;
import com.qianjh.ryzen.mapper.ShortLinkMapper;
import com.qianjh.ryzen.service.ShortLinkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShortLinkServiceImpl extends ServiceImpl<ShortLinkMapper, ShortLink> implements ShortLinkService {
    private static final String CACHE_PREFIX = "short-link:";
    private static final Duration CACHE_TTL = Duration.ofHours(24);

    private final ReactiveStringRedisTemplate redisTemplate;

    @Override
    public ShortLink getByCode(Long oemId, String code) {
        return getOne(new LambdaQueryWrapper<ShortLink>()
                .eq(ShortLink::getOemId, oemId)
                .eq(ShortLink::getCode, code)
        );
    }

    @Override
    public Mono<String> getRedirectUrl(Long oemId, String code) {
        String cacheKey = CACHE_PREFIX + code;

        return redisTemplate.opsForValue()
                .get(cacheKey)
                .flatMap(targetUrl -> {
                    // 缓存命中
                    if (StringUtils.hasText(targetUrl)) {
                        return Mono.just(targetUrl);
                    }
                    return loadFromDatabase(oemId, code, cacheKey);
                })
                .switchIfEmpty(Mono.defer(() ->
                        loadFromDatabase(oemId, code, cacheKey))
                );
    }

    private Mono<String> loadFromDatabase(Long oemId, String code, String cacheKey) {
        // TODO 缓存穿透
        return Mono.fromCallable(() -> getByCode(oemId, code))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(link -> {
                    String redirectUrl = link.getRedirectUrl();
                    if (!StringUtils.hasText(redirectUrl)) {
                        return Mono.empty();
                    }

                    // 写入 Redis，缓存失败不影响正常跳转
                    return redisTemplate.opsForValue()
                            .set(cacheKey, redirectUrl, CACHE_TTL)
                            .onErrorResume(ex -> {
                                log.warn("Short link cache write failed, code: {}", code, ex);
                                return Mono.just(false);
                            })
                            .thenReturn(redirectUrl);
                });
    }
}
