package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.ServiceAccount;
import com.qianjh.ryzen.framework.common.dto.Operator;
import com.qianjh.ryzen.service.dto.ManagePatchServiceAccountReq;
import com.qianjh.ryzen.service.dto.ManagePostServiceAccountReq;

public interface ServiceAccountService extends IService<ServiceAccount> {
    ServiceAccount getById(Long oemId, Long id);

    ServiceAccount getByUk(Long oemId, Long accountId);

    ServiceAccount create(Long oemId, ManagePostServiceAccountReq body, Operator operator);

    boolean patch(ServiceAccount entity, ManagePatchServiceAccountReq body, Operator operator);
}
