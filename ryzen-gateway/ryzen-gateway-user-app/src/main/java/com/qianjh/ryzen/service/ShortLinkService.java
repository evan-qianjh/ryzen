package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.ShortLink;
import reactor.core.publisher.Mono;

public interface ShortLinkService extends IService<ShortLink> {

    ShortLink getByCode(Long oemId, String code);

    Mono<String> getRedirectUrl(Long oemId, String code);
}
