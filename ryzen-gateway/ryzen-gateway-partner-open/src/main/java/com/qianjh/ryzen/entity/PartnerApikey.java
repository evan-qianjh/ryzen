package com.qianjh.ryzen.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.qianjh.ryzen.framework.common.dict.CommonValidityState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
@TableName("partner_apikey")
public class PartnerApikey {
    @TableId
    private Long id;
    private Long oemId;
    private Long partnerId;

    private String name;
    private String apikey;
    private String publicKey;

    private CommonValidityState state;
    private LocalDateTime expireTime;

    private LocalDateTime createdTime;
}
