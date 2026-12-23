package com.qianjh.ryzen.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.qianjh.ryzen.entity.ImAccount;
import com.qianjh.ryzen.entity.ImConversation;
import com.qianjh.ryzen.entity.ImMessage;
import com.qianjh.ryzen.entity.ServiceAccount;
import com.qianjh.ryzen.ims.enums.ImType;
import com.qianjh.ryzen.ims.stream.scheduler_to_app.report.SchedulerToAppReportMessage;

public interface ImConversationService extends IService<ImConversation> {
    ImConversation getById(Long oemId, Long id);

    ImConversation getByUk(Long oemId, ImType imType, String code);

    ImConversation create(ImAccount imAccount, String code, String title, String subTitle, String avatar);

    ImConversation createIfAbsent(ImAccount imAccount, String code, String title, String subTitle, String avatar);

    boolean recordLastMessage(ImConversation entity, ImMessage message, SchedulerToAppReportMessage.Body schedulerMessage);

    boolean updateServiceAccount(ImConversation entity, ServiceAccount serviceAccount);
    boolean updateImAccount(ImConversation entity, ImAccount imAccount);
}
