package com.qianjh.ryzen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @author QianJH
 */
@Data
@TableName("oem")
public class Oem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String symbol;

    private Boolean enabled;

    /**
     * 合作伙伴消息域名Host
     * format: 'https://partner-openapi.{oem}'
     * e.g.: https://partner-openapi.qianjh.com
     */
    private String partnerNotifyHost;
}
