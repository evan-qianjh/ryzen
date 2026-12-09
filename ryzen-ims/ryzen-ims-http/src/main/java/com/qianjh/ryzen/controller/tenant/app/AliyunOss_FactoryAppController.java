package com.qianjh.ryzen.controller.tenant.app;

import com.qianjh.ryzen.controller.tenant.app.dto.PostUploadTokenReq;
import com.qianjh.ryzen.framework.common.header.GatewayHeaderTenant;
import com.qianjh.ryzen.framework.http.controller.tenant._TenantAppController;
import com.qianjh.ryzen.framework.http.model.Resp;
import com.qianjh.ryzen.framework.http.model.RespMc;
import com.qianjh.ryzen.framework.http.webmvc.util.McUtils;
import com.qianjh.ryzen.ims.enums.OssDomain;
import com.qianjh.ryzen.ims.enums.OssTenantAccountCategory;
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

import static com.qianjh.ryzen.framework.http.controller.tenant._TenantAppController.PATH_PREFIX;

@Slf4j
@Tag(name = "阿里云OSS")
@RestController
@RequestMapping(PATH_PREFIX)
@RequiredArgsConstructor
public class AliyunOss_FactoryAppController extends _TenantAppController {

    private final PluginAliyunOssService pluginAliyunOssService;

    private final static OssDomain OSS_DOMAIN = OssDomain.TENANT_ACCOUNT;

    /**
     * 工厂端允许申请上传凭证的文件类目。
     */
    private static final Set<String> CATEGORIES = new HashSet<>();

    static {
        for (OssTenantAccountCategory category : OSS_DOMAIN.getCategories()) {
            CATEGORIES.add(category.getSymbol());
        }
    }

    @Operation(summary = "创建阿里云OSS上传凭证")
    @PostMapping("/aliyun-oss-upload-token")
    public Resp<AliyunOssUploadToken> post(@RequestHeader(GatewayHeaderTenant.OEM_ID) Long oemId,
                                           @RequestHeader(GatewayHeaderTenant.TENANT_ID) Long tenantId,
                                           @RequestHeader(GatewayHeaderTenant.ACCOUNT_ID) Long accountId,
                                           @RequestBody @Validated PostUploadTokenReq body) {
        String category = body.getCategory().toLowerCase();
        if (!CATEGORIES.contains(category)) {
            return Resp.failure(McUtils.i18n(RespMc.ILLEGAL_ARGUMENT));
        }

        String fileName = body.getFileName();
        AliyunOssUploadToken entity = pluginAliyunOssService.createToken(oemId, tenantId, OSS_DOMAIN.getSymbol(), accountId, category, fileName);
        return Resp.successOf(entity);
    }
}
