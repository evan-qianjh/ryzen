package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.ImCard;

public interface ImCardService extends IService<ImCard> {
    ImCard getById(Long oemId, Long tenantId, Long id);
}
