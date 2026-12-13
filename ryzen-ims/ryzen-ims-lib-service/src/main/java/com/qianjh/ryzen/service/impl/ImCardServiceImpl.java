package com.qianjh.ryzen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.qianjh.ryzen.entity.ImCard;
import com.qianjh.ryzen.mapper.ImCardMapper;
import com.qianjh.ryzen.service.ImCardService;
import org.springframework.stereotype.Service;

@Service
public class ImCardServiceImpl extends ServiceImpl<ImCardMapper, ImCard> implements ImCardService {
    @Override
    public ImCard getById(Long oemId, Long tenantId, Long id) {
        return getOne(new LambdaQueryWrapper<ImCard>()
                .eq(ImCard::getOemId, oemId)
                .eq(ImCard::getTenantId, tenantId)
                .eq(ImCard::getId, id)
        );
    }
}
