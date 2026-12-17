package com.qianjh.ryzen.framework.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 操作者
 *
 * @author QianJH
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Operator {
    /**
     * 身份
     */
    private Identity identity;
    /**
     * ID
     */
    private Long id;
    /**
     * 名称
     */
    private String name;

    /**
     * 身份
     */
    public enum Identity {
        /**
         * 控制台账户
         */
        CONSOLE_ACCOUNT,
        /**
         * SAAS账户
         */
        @Deprecated // CONSOLE_ACCOUNT
        SAAS_ACCOUNT,
        /**
         * OEM账户
         */
        @Deprecated // 废弃
        OEM_ACCOUNT,
        /**
         * 租户账户
         */
        @Deprecated
        TENANT_ACCOUNT, // MANAGE_ACCOUNT
        /**
         * 管理系统账户
         */
        MANAGE_ACCOUNT,
        /**
         * 用户账户
         */
        USER_ACCOUNT,
        /**
         * 用户APIKEY
         */
        USER_APIKEY,
        /**
         * 合作方账户
         */
        PARTNER_ACCOUNT,
        /**
         * 合作方APIKEY
         */
        PARTNER_APIKEY,
    }
}
