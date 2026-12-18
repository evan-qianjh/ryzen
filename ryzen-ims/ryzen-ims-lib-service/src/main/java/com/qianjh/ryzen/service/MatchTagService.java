package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.MatchTag;
import com.qianjh.ryzen.service.dto.ManagePatchMatchTagReq;
import com.qianjh.ryzen.service.dto.ManagePostMatchTagReq;

import java.util.List;

public interface MatchTagService extends IService<MatchTag> {
    MatchTag getById(Long oemId, Long id);

    MatchTag getByUk(Long oemId, String tag);

    List<MatchTag> listByIds(Long oemId, List<Long> ids);

    MatchTag create(Long oemId, ManagePostMatchTagReq body);

    boolean patch(MatchTag entity, ManagePatchMatchTagReq body);
}
