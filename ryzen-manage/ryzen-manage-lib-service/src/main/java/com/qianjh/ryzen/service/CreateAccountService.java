package com.qianjh.ryzen.service;

import com.qianjh.ryzen.entity.Account;
import com.qianjh.ryzen.service.dto.PostAccountReq;
import org.apache.commons.lang3.tuple.Pair;

/**
 *
 * @author QianJH
 */
public interface CreateAccountService {
    Pair<Account, String> create(Long oemId, PostAccountReq body);
}
