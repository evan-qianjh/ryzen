package com.qianjh.ryzen.framework.http.controller.partner;

import com.qianjh.ryzen.framework.common.dto.Operator;
import com.qianjh.ryzen.framework.http.controller._Controller;

/**
 * 合作方OPENAPI
 *
 * @author QianJH
 */
public abstract class _PartnerOpenController extends _Controller {
    public static final String PATH_PREFIX = "/partner/open";
    public static final String PUBLIC_PATH_PREFIX = PATH_PREFIX + PUBLIC;
    public static final String OPERATOR_NAME = "OPENAPI";

    /**
     * 构建操作者
     *
     * @param id   ID
     * @param name 名称
     * @return 操作者
     */
    public Operator buildOperator(Long id, String name) {
        return buildOperator(id, name, Operator.Identity.PARTNER_APIKEY);
    }
}
