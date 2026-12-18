package com.qianjh.ryzen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.qianjh.ryzen.entity.MatchTag;
import com.qianjh.ryzen.ims.enums.MatchTagStatus;
import com.qianjh.ryzen.mapper.MatchTagMapper;
import com.qianjh.ryzen.service.MatchTagService;
import com.qianjh.ryzen.service.dto.ManagePatchMatchTagReq;
import com.qianjh.ryzen.service.dto.ManagePostMatchTagReq;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class MatchTagServiceImpl extends ServiceImpl<MatchTagMapper, MatchTag> implements MatchTagService {

    @Override
    public MatchTag getById(Long oemId, Long id) {
        return getOne(new LambdaQueryWrapper<MatchTag>()
                .eq(MatchTag::getOemId, oemId)
                .eq(MatchTag::getId, id)
        );
    }

    @Override
    public MatchTag getByUk(Long oemId, String tag) {
        return getOne(new LambdaQueryWrapper<MatchTag>()
                .eq(MatchTag::getOemId, oemId)
                .eq(MatchTag::getTag, tag)
        );
    }

    @Override
    public List<MatchTag> listByIds(Long oemId, List<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        return list(new LambdaQueryWrapper<MatchTag>()
                .eq(MatchTag::getOemId, oemId)
                .in(MatchTag::getId, ids)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public MatchTag create(Long oemId, ManagePostMatchTagReq body) {
        MatchTag entity = MatchTag.builder()
                .oemId(oemId)
                .tag(body.tag())
                .groupName(body.group())
                .status(MatchTagStatus.ENABLED)
                .build();
        save(entity);
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean patch(MatchTag entity, ManagePatchMatchTagReq body) {
        return lambdaUpdate()
                .set(body.status() != null, MatchTag::getStatus, body.status())
                .set(body.group() != null, MatchTag::getGroupName, body.group())
                //
                .eq(MatchTag::getOemId, entity.getId())
                .eq(MatchTag::getId, entity.getId())
                .update();
    }
}
