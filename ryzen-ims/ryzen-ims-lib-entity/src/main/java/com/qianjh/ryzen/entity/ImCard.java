package com.qianjh.ryzen.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.qianjh.ryzen.ims.enums.ImType;
import com.qianjh.ryzen.ims.enums.MessageCardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@TableName(_Schema.TABLE_PREFIX + "im_card")
public class ImCard {
    @TableId
    private Long id;
    private Long oemId;
    private Long tenantId;
    private ImType imType;
    private MessageCardType type;
    private String coverImage;
    private String title;
    private String subTitle;

    // TODO 通过标签方式匹配品牌？
}
