package com.qianjh.ryzen.controller.manage.app;

import com.qianjh.ryzen.controller.manage.app.dto.PostUploadTokenReq;
import com.qianjh.ryzen.framework.common.header.GatewayHeaderManageApp;
import com.qianjh.ryzen.framework.http.controller.manage._ManageAppController;
import com.qianjh.ryzen.framework.http.model.Resp;
import com.qianjh.ryzen.framework.http.model.RespMc;
import com.qianjh.ryzen.framework.http.webmvc.util.McUtils;
import com.qianjh.ryzen.ims.enums.OssDomain;
import com.qianjh.ryzen.plugin.aliyun.oss.service.PluginAliyunOssService;
import com.qianjh.ryzen.plugin.aliyun.oss.service.dto.AliyunOssUploadToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.qianjh.ryzen.framework.http.controller.manage._ManageAppController.PATH_PREFIX;

@Slf4j
@Tag(name = "阿里云OSS")
@RestController
@RequestMapping(PATH_PREFIX)
@RequiredArgsConstructor
public class AliyunOss_ManageAppController extends _ManageAppController {

    private final PluginAliyunOssService pluginAliyunOssService;

    private final static OssDomain OSS_DOMAIN = OssDomain.MANAGE_ACCOUNT;

    @Operation(summary = "创建阿里云OSS上传凭证")
    @PostMapping("/aliyun-oss-upload-token")
    public Resp<AliyunOssUploadToken> post(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                                           @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                                           @RequestBody @Validated PostUploadTokenReq body) {
        String category = body.getCategory().toLowerCase();
        if (!OSS_DOMAIN.getCategories().contains(category)) {
            return Resp.failure(McUtils.i18n(RespMc.ILLEGAL_ARGUMENT));
        }

        String fileName = body.getFileName();
        AliyunOssUploadToken entity = pluginAliyunOssService.createMixedToken(oemId, category, fileName);
        return Resp.successOf(entity);
    }
}
