package com.qianjh.ryzen.controller.partner.open;

import com.qianjh.ryzen.controller.partner.dto.PostUploadTokenReq;
import com.qianjh.ryzen.framework.common.dto.Operator;
import com.qianjh.ryzen.framework.common.header.GatewayHeaderPartnerOpen;
import com.qianjh.ryzen.framework.http.controller.partner._PartnerOpenController;
import com.qianjh.ryzen.framework.http.model.Resp;
import com.qianjh.ryzen.framework.http.model.RespMc;
import com.qianjh.ryzen.framework.http.webmvc.util.McUtils;
import com.qianjh.ryzen.plugin.aliyun.oss.service.PluginAliyunOssService;
import com.qianjh.ryzen.plugin.aliyun.oss.service.dto.AliyunOssUploadToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

import static com.qianjh.ryzen.framework.http.controller.partner._PartnerOpenController.PATH_PREFIX;

@Slf4j
@Tag(name = "阿里云OSS")
@RestController
@RequestMapping(PATH_PREFIX)
@RequiredArgsConstructor
public class AliyunOss_PartnerOpenController extends _PartnerOpenController {

    private final PluginAliyunOssService pluginAliyunOssService;

    /**
     * 允许的类目。
     */
    private static final Set<String> CATEGORIES = new HashSet<>();

    static {
        CATEGORIES.add("ims_message_file");
    }

    @Operation(summary = "创建阿里云OSS上传凭证")
    @PostMapping("/aliyun-oss-upload-token")
    public Resp<AliyunOssUploadToken> post(@RequestHeader(GatewayHeaderPartnerOpen.OEM_ID) Long oemId,
                                           @RequestHeader(GatewayHeaderPartnerOpen.PARTNER_ID) Long partnerId,
                                           @RequestHeader(GatewayHeaderPartnerOpen.APIKEY_ID) Long apikeyId,
                                           @RequestBody @Validated PostUploadTokenReq body) {
        Operator operator = buildOperator(apikeyId, OPERATOR_NAME);
        log.info("创建阿里云OSS上传凭证 ::: partnerId={}, body={}, operator={}", partnerId, body, operator);

        String category = body.getCategory().toLowerCase();
        if (!CATEGORIES.contains(category)) {
            return Resp.failure(McUtils.i18n(RespMc.ILLEGAL_ARGUMENT));
        }

        String fileName = body.getFileName();
        AliyunOssUploadToken entity = pluginAliyunOssService.createMixedToken(oemId, category, fileName);
        return Resp.successOf(entity);
    }
}
