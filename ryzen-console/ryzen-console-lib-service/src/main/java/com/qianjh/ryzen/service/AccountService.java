package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.Account;
import com.qianjh.ryzen.framework.common.dto.ClientInfo;
import com.qianjh.ryzen.service.dto.PatchAccountReq;
import com.qianjh.ryzen.service.dto.PostAccountReq;

/**
 *
 * @author QianJH
 */
public interface AccountService extends IService<Account> {

    Account create(PostAccountReq body);

    /**
     * 根据用户名查询
     *
     * @param username 用户名
     * @return 账户
     */
    Account getByUsername(String username);

    /**
     * @param clientInfo 客户端信息
     * @param username   用户名
     * @param password   密码
     * @param totp       TOTP
     * @return token
     */
    Account passwordLogin(ClientInfo clientInfo, String username, String password, Integer totp);

    boolean patch(Long id, PatchAccountReq body);
}
