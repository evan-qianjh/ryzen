package com.qianjh.ryzen.service;

import java.util.Set;

public interface AccountPermissionService {

    Set<String> getPermissions(Long oemId, Long accountId);
}
