package com.qianjh.ryzen.framework.http.service;

import java.util.Set;

public interface CheckPermissionService {

    /**
     * 是否有控制台权限
     * @param pathPrefix 路径前缀
     * @param subjectId 主体
     * @param symbol OEM
     * @return 是否有权限
     */
    boolean hasConsolePermission(String pathPrefix, Long subjectId, String symbol);

    /**
     * 刷新控制台权限
     * @param pathPrefix 路径前缀
     * @param subjectId 主体
     * @param symbols  权限标识
     */
    void refreshConsolePermissions(String pathPrefix, Long subjectId, Set<String> symbols);

    /**
     * 刷新管理员控制台权限
     * @param pathPrefix 路径前缀
     * @param subjectId 主体
     */
    void refreshAdministratorConsolePermissions(String pathPrefix, Long subjectId);

    /**
     * 是否有OEM权限
     * @param pathPrefix 路径前缀
     * @param oemId OEM
     * @param subjectId 主体
     * @param symbol 权限标识
     * @return 是否有权限
     */
    boolean hasOemPermission(String pathPrefix, Long oemId, Long subjectId, String symbol);

    /**
     * 刷新OEM权限
     * @param pathPrefix 路径前缀
     * @param oemId OEM
     * @param subjectId 主体
     * @param symbols 权限标识
     */
    void refreshOemPermissions(String pathPrefix, Long oemId, Long subjectId, Set<String> symbols);

    /**
     * 刷新管理员OEM权限
     * @param pathPrefix 路径前缀
     * @param oemId OEM
     * @param subjectId 主体
     */
    void refreshAdministratorOemPermissions(String pathPrefix, Long oemId, Long subjectId);

}
