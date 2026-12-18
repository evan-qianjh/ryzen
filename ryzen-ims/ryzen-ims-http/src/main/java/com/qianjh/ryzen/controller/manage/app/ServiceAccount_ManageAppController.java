package com.qianjh.ryzen.controller.manage.app;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.qianjh.ryzen.controller.manage.app.dto.GetServiceAccountsResp;
import com.qianjh.ryzen.controller.manage.app.dto.PostMatchTagsByDomainReq;
import com.qianjh.ryzen.controller.manage.app.dto.PutServiceAccountOnlineReq;
import com.qianjh.ryzen.entity.MatchTag;
import com.qianjh.ryzen.entity.ServiceAccount;
import com.qianjh.ryzen.framework.common.dto.OffsetPage;
import com.qianjh.ryzen.framework.common.dto.Operator;
import com.qianjh.ryzen.framework.common.dto.Receipt;
import com.qianjh.ryzen.framework.common.header.GatewayHeaderManageApp;
import com.qianjh.ryzen.framework.common.util.IdUtils;
import com.qianjh.ryzen.framework.http.controller.manage._ManageAppController;
import com.qianjh.ryzen.framework.http.model.Resp;
import com.qianjh.ryzen.framework.http.model.RespMc;
import com.qianjh.ryzen.framework.http.webmvc.util.McUtils;
import com.qianjh.ryzen.framework.http.webmvc.util.PageUtils;
import com.qianjh.ryzen.ims.enums.ServiceAccountStatus;
import com.qianjh.ryzen.mapper.ServiceAccountMapper;
import com.qianjh.ryzen.service.MatchTagService;
import com.qianjh.ryzen.service.MatchTagServiceAccountService;
import com.qianjh.ryzen.service.ServiceAccountService;
import com.qianjh.ryzen.service.dto.ManagePatchServiceAccountReq;
import com.qianjh.ryzen.service.dto.ManagePostServiceAccountReq;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

import static com.qianjh.ryzen.framework.http.controller.manage._ManageAppController.PATH_PREFIX;

@Slf4j
@Tag(name = "服务账号")
@RestController
@RequestMapping(PATH_PREFIX)
@RequiredArgsConstructor
public class ServiceAccount_ManageAppController extends _ManageAppController {

    private final MatchTagService matchTagService;
    private final ServiceAccountMapper serviceAccountMapper;
    private final ServiceAccountService serviceAccountService;
    private final MatchTagServiceAccountService matchTagServiceAccountService;


    @Operation(summary = "分页查询")
    @GetMapping("/service-accounts")
    public Resp<OffsetPage<GetServiceAccountsResp>> page(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                                                         @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long _accountId,
                                                         @RequestParam(required = false) Long accountId,
                                                         @RequestParam(required = false) ServiceAccountStatus status,
                                                         //
                                                         @RequestParam(required = false, defaultValue = DEFAULT_PAGE_INDEX) Integer pageIndex,
                                                         @RequestParam(required = false, defaultValue = DEFAULT_PAGE_SIZE) Integer pageSize) {
        Page<ServiceAccount> page = serviceAccountMapper.selectJoinPage(new Page<>(pageIndex, pageSize), new MPJLambdaWrapper<ServiceAccount>()
                .eq(ServiceAccount::getOemId, oemId)
                .eq(accountId != null, ServiceAccount::getAccountId, accountId)
                .eq(status != null, ServiceAccount::getStatus, status)
                .orderByDesc(ServiceAccount::getId)
        );
        if (page.getRecords().isEmpty()) {
            return Resp.successOf(PageUtils.wrap(page, Collections.emptyList()));
        }

        //
        List<GetServiceAccountsResp> records = page.getRecords().stream()
                .map(e -> GetServiceAccountsResp.builder()
                        .id(IdUtils.toString(e.getId()))
                        .accountId(IdUtils.toString(e.getAccountId()))
                        .status(e.getStatus())
                        .remark(e.getRemark())
                        .build()
                ).toList();
        OffsetPage<GetServiceAccountsResp> result = PageUtils.wrap(page, records);
        return Resp.successOf(result);
    }

    @Operation(summary = "创建")
    @PostMapping("/service-account")
    public Resp<Receipt> create(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                                @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                                @RequestHeader(GatewayHeaderManageApp.ACCOUNT_NAME) String accountName,
                                @RequestBody @Validated ManagePostServiceAccountReq body) {
        Operator operator = buildOperator(accountId, accountName);

        ServiceAccount entity = serviceAccountService.getByUk(oemId, body.accountId());
        if (entity != null) {
            return Resp.failure(McUtils.i18n(RespMc.TARGET_ALREADY_EXIST));
        }
        entity = serviceAccountService.create(oemId, body, operator);

        // 如果指定了标签，则直接分配标签
        if (body.matchTagIds() != null && !body.matchTagIds().isEmpty()) {
            List<MatchTag> matchTags = matchTagService.listByIds(oemId, body.matchTagIds());

            for (MatchTag matchTag : matchTags) {
                matchTagServiceAccountService.createIfAbsent(matchTag, entity, operator);
            }
        }

        return Resp.successOf(Receipt.build(entity.getId()));
    }

    @Operation(summary = "修改")
    @PatchMapping("/service-account/{id}")
    public Resp<?> patch(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                         @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                         @RequestHeader(GatewayHeaderManageApp.ACCOUNT_NAME) String accountName,
                         @PathVariable Long id,
                         @RequestBody @Validated ManagePatchServiceAccountReq body) {
        Operator operator = buildOperator(accountId, accountName);

        ServiceAccount entity = serviceAccountService.getById(oemId, id);
        if (entity == null) {
            return Resp.failure(McUtils.i18n(RespMc.TARGET_NOT_EXIST));
        }
        boolean success = serviceAccountService.patch(entity, body, operator);
        return success ? Resp.success() : Resp.failure();
    }

    @Operation(summary = "创建匹配标签")
    @PostMapping("/service-account/{id}/match-tags")
    public Resp<?> createMatchTags(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                                   @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                                   @RequestHeader(GatewayHeaderManageApp.ACCOUNT_NAME) String accountName,
                                   @PathVariable Long id,
                                   @RequestBody @Validated PostMatchTagsByDomainReq body) {
        Operator operator = buildOperator(accountId, accountName);

        ServiceAccount serviceAccount = serviceAccountService.getById(oemId, id);
        if (serviceAccount == null) {
            return Resp.failure(McUtils.i18n(RespMc.TARGET_NOT_EXIST));
        }

        List<MatchTag> matchTags = matchTagService.listByIds(oemId, body.matchTagIds());

        for (MatchTag matchTag : matchTags) {
            matchTagServiceAccountService.createIfAbsent(matchTag, serviceAccount, operator);
        }

        return Resp.success();
    }

    @Operation(summary = "上/下线(使用者视角)")
    @PutMapping("/service-account/online")
    public Resp<?> putOnline(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                             @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                             @RequestHeader(GatewayHeaderManageApp.ACCOUNT_NAME) String accountName,
                             @RequestBody @Validated PutServiceAccountOnlineReq body) {
        Operator operator = buildOperator(accountId, accountName);
        ServiceAccount entity = serviceAccountService.getByUk(oemId, accountId);
        if (entity == null) {
            return Resp.failure(McUtils.i18n(RespMc.TARGET_NOT_EXIST));
        }

        ManagePatchServiceAccountReq patchBody = ManagePatchServiceAccountReq.builder()
                .online(body.online())
                .build();
        boolean success = serviceAccountService.patch(entity, patchBody, operator);
        return success ? Resp.success() : Resp.failure();
    }
}
