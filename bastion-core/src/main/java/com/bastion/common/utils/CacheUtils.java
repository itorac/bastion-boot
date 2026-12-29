package com.bastion.common.utils;

import java.util.Set;
import com.bastion.common.utils.spring.SpringUtils;
import com.bastion.framework.cache.BastionCacheStore;

/**
 * 本地/分布式缓存工具类（委托给 BastionCacheStore，按部署模式自动选择 Caffeine 或 Redis）
 *
 * @author itorac
 */
public class CacheUtils
{
    private static final String SYS_CACHE = "sys-cache";

    private static BastionCacheStore store()
    {
        return SpringUtils.getBean(BastionCacheStore.class);
    }

    public static Object get(String key)
    {
        return get(SYS_CACHE, key);
    }

    public static Object get(String key, Object defaultValue)
    {
        Object value = get(key);
        return value != null ? value : defaultValue;
    }

    public static void put(String key, Object value)
    {
        put(SYS_CACHE, key, value);
    }

    public static void remove(String key)
    {
        remove(SYS_CACHE, key);
    }

    public static Object get(String cacheName, String key)
    {
        return store().get(cacheName, key);
    }

    public static Object get(String cacheName, String key, Object defaultValue)
    {
        Object value = get(cacheName, key);
        return value != null ? value : defaultValue;
    }

    public static void put(String cacheName, String key, Object value)
    {
        store().put(cacheName, key, value, 1800);
    }

    public static void remove(String cacheName, String key)
    {
        store().remove(cacheName, key);
    }

    public static void removeAll(String cacheName)
    {
        store().clear(cacheName);
    }

    public static void removeByKeys(Set<String> keys)
    {
        removeByKeys(SYS_CACHE, keys);
    }

    public static void removeByKeys(String cacheName, Set<String> keys)
    {
        for (String key : keys)
        {
            remove(cacheName, key);
        }
    }

    public static Set<String> getCacheKeys(String cacheName)
    {
        return store().keys(cacheName);
    }

    public static String[] getCacheNames()
    {
        // 缓存命名空间由具体业务按需创建，监控页面展示已使用的命名空间
        return new String[] { SYS_CACHE, "sys-config", "sys-dict", "authz", "login:retry", "login:ip", "ip:location" };
    }
}
