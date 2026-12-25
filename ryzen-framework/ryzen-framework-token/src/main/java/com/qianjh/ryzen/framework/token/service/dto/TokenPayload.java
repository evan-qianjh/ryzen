package com.qianjh.ryzen.framework.token.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Token 负载
 *
 * @author QianJH
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class TokenPayload {
    /* 标准claim -------------------------------------- */

    /**
     * JWT ID（标准 claim：jti）
     */
    private String jti;
    /**
     * 签发时间（标准 claim：iat，单位秒）
     */
    private Long iat;
    /**
     * 过期时间（标准 claim：exp，单位秒）
     */
    private Long exp;

    /* 扩展claim -------------------------------------- */

    /**
     * Token 类型
     */
    private TokenType tokenType;
    /**
     * OEM ID（subject为console时,为null）
     */
    private String oemId;
    /**
     * 主体 ID，例如工厂账号登录，它的subjectId是factoryId
     */
    private String subjectId;
    /**
     * 账户 ID
     */
    private String accountId;
    /**
     * 账户名称
     */
    private String accountName;

}
