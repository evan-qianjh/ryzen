package com.qianjh.ryzen.controller.manage.app;

import com.qianjh.ryzen.controller.manage.app.dto.GetMessageEncryptorResp;
import com.qianjh.ryzen.framework.common.header.GatewayHeaderManageApp;
import com.qianjh.ryzen.framework.common.util.IdUtils;
import com.qianjh.ryzen.framework.http.controller.manage._ManageAppController;
import com.qianjh.ryzen.framework.http.model.Resp;
import com.qianjh.ryzen.framework.security.config.RsaProperties;
import com.qianjh.ryzen.framework.security.config.SecurityProperties;
import com.qianjh.ryzen.framework.security.service.RyzenMessageService;
import com.qianjh.ryzen.framework.security.util.RSAUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.interfaces.RSAPublicKey;

import static com.qianjh.ryzen.framework.http.controller.manage._ManageAppController.PUBLIC_PATH_PREFIX;

@Slf4j
@Tag(name = "public-消息加密器")
@RestController
@RequestMapping(PUBLIC_PATH_PREFIX)
@RequiredArgsConstructor
public class Public_MessageEncryptor_ManageAppController extends _ManageAppController {

    private final RyzenMessageService ryzenPayloadCryptoService;
    private final SecurityProperties securityProperties;

    @Operation(summary = "获取")
    @GetMapping("/message-encryptor")
    public Resp<GetMessageEncryptorResp> get(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId) {
        RsaProperties properties = securityProperties.getMessage();
        RSAPublicKey publicKey = ryzenPayloadCryptoService.getPublicKey(properties);
        Long keyId = properties.getCurrentKeyId();

        GetMessageEncryptorResp result = GetMessageEncryptorResp.builder()
                .keyId(IdUtils.toString(keyId))
                .publicKey(RSAUtils.toString(publicKey))
                .build();

        return Resp.successOf(result);
    }
}
