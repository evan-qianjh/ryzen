package com.qianjh.ryzen.controller.manage.app;

import com.qianjh.ryzen.controller.manage.app.dto.PostAssignmentReq;
import com.qianjh.ryzen.framework.common.dto.Receipt;
import com.qianjh.ryzen.framework.common.header.GatewayHeaderManageApp;
import com.qianjh.ryzen.framework.http.controller.manage._ManageAppController;
import com.qianjh.ryzen.framework.http.model.Resp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.qianjh.ryzen.framework.http.controller.manage._ManageAppController.PATH_PREFIX;

@Slf4j
@Tag(name = "分配")
@RestController
@RequestMapping(PATH_PREFIX)
@RequiredArgsConstructor
public class Assignment_ManageAppController extends _ManageAppController {

    @Operation(summary = "创建")
    @PostMapping("/assignment")
    public Resp<Receipt> post(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                              @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                              @RequestBody @Validated PostAssignmentReq body) {

        // TODO
        return Resp.successOf(null);
    }
}
