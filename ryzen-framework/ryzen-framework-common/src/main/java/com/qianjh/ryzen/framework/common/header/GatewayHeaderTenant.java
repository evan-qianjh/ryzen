package com.qianjh.ryzen.framework.common.header;

/**
 *
 * @author QianJH
 */
@Deprecated // GatewayHeaderManageApp
public class GatewayHeaderTenant extends GatewayHeader {
    /**
     * OEM ID
     */
    public static final String OEM_ID = PREFIX + "oem-id";

    /**
     * 租户ID
     */
    public static final String TENANT_ID = PREFIX + "tenant-id";

    /**
     * 账户ID
     */
    public static final String ACCOUNT_ID = PREFIX + "account-id";
    /**
     * 账户名称
     */
    public static final String ACCOUNT_NAME = PREFIX + "account-name";
}
