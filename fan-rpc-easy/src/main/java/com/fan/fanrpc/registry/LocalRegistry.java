package com.fan.fanrpc.registry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 本地注册中心
 */
public class LocalRegistry {

    /**
     * 注册信息存储
     */
    private static final Map<String, Class<?>> map = new ConcurrentHashMap<>();

    /**
     * 注册服务
     *
     * @param serviceName 服务名
     * @param implClass   实现类
     */
    public static void register(String serviceName, Class<?> implClass) {
        if (serviceName == null || serviceName.isBlank()) {
            throw new IllegalArgumentException("serviceName 不能为空");
        }
        if (implClass == null) {
            throw new IllegalArgumentException("implClass 不能为空");
        }
        map.put(serviceName, implClass);
    }

    /**
     * 获取服务
     *
     * @param serviceName 服务名
     * @return 实现类（不存在则返回 null）
     */
    public static Class<?> get(String serviceName) {
        if (serviceName == null || serviceName.isBlank()) {
            return null;
        }
        return map.get(serviceName);
    }

    /**
     * 删除服务
     *
     * @param serviceName 服务名
     */
    public static void remove(String serviceName) {
        if (serviceName == null || serviceName.isBlank()) {
            return;
        }
        map.remove(serviceName);
    }
}
