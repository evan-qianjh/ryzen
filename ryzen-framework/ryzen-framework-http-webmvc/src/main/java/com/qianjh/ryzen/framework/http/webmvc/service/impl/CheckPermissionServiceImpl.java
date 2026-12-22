package com.qianjh.ryzen.framework.http.webmvc.service.impl;

import com.qianjh.ryzen.framework.http.service.CheckPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CheckPermissionServiceImpl implements CheckPermissionService {

    private static final String ADMINISTRATOR_SYMBOL = "*";
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean hasConsolePermission(String pathPrefix, Long subjectId, String symbol) {
        String key = buildConsoleCacheKey(pathPrefix, subjectId);
        Map<Object, Boolean> members = stringRedisTemplate.opsForSet().isMember(key, symbol, ADMINISTRATOR_SYMBOL);
        return members != null && members.values().stream()
                .anyMatch(Boolean.TRUE::equals);
    }

    @Override
    public void refreshConsolePermissions(String pathPrefix, Long subjectId, Set<String> symbols) {
        String key = buildConsoleCacheKey(pathPrefix, subjectId);

        // 删除已有的
        stringRedisTemplate.delete(key);

        // 设置新的
        if (symbols != null && !symbols.isEmpty()) {
            stringRedisTemplate.opsForSet().add(key, symbols.toArray(String[]::new));
        }
    }

    @Override
    public void refreshAdministratorConsolePermissions(String pathPrefix, Long subjectId) {
        String key = buildConsoleCacheKey(pathPrefix, subjectId);

        // 删除已有的
        stringRedisTemplate.delete(key);

        stringRedisTemplate.opsForSet().add(key, ADMINISTRATOR_SYMBOL);
    }


    @Override
    public boolean hasOemPermission(String pathPrefix, Long oemId, Long subjectId, String symbol) {
        String key = buildOemCacheKey(pathPrefix, oemId, subjectId);
        Map<Object, Boolean> members = stringRedisTemplate.opsForSet().isMember(key, symbol, ADMINISTRATOR_SYMBOL);
        return members != null && members.values().stream()
                .anyMatch(Boolean.TRUE::equals);
    }

    @Override
    public void refreshOemPermissions(String pathPrefix, Long oemId, Long subjectId, Set<String> symbols) {
        String key = buildOemCacheKey(pathPrefix, oemId, subjectId);

        // 删除已有的
        stringRedisTemplate.delete(key);

        // 设置新的
        if (symbols != null && !symbols.isEmpty()) {
            stringRedisTemplate.opsForSet().add(key, symbols.toArray(String[]::new));
        }
    }

    @Override
    public void refreshAdministratorOemPermissions(String pathPrefix, Long oemId, Long subjectId) {
        String key = buildOemCacheKey(pathPrefix, oemId, subjectId);

        // 删除已有的
        stringRedisTemplate.delete(key);

        stringRedisTemplate.opsForSet().add(key, ADMINISTRATOR_SYMBOL);
    }

    private String buildConsoleCacheKey(String pathPrefix, Long subjectId) {
        return String.format("subject_permissions:console:%s:%s", pathPrefix, subjectId);
    }

    private String buildOemCacheKey(String pathPrefix, Long oemId, Long subjectId) {
        return String.format("subject_permissions:oem:%s:%s:%s", oemId, pathPrefix, subjectId);
    }

}
