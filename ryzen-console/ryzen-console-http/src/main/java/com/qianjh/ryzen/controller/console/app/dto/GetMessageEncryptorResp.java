package com.qianjh.ryzen.controller.console.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class GetMessageEncryptorResp {
    private String keyId;
    private String publicKey;
}
