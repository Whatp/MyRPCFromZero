package com.mei.myRPCVersion7.client;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 客户端服务缓存，用于缓存服务地址列表
 */
public class ServiceCache {
    // 服务地址缓存，key为服务名，value为地址列表
    private final Map<String, List<InetSocketAddress>> serviceCache = new ConcurrentHashMap<>();
    
    /**
     * 更新服务地址缓存
     * @param serviceName 服务名
     * @param addresses 地址列表
     */
    public void updateServiceCache(String serviceName, List<InetSocketAddress> addresses) {
        serviceCache.put(serviceName, new CopyOnWriteArrayList<>(addresses));
    }
    
    /**
     * 获取服务地址列表
     * @param serviceName 服务名
     * @return 地址列表
     */
    public List<InetSocketAddress> getServiceAddresses(String serviceName) {
        return serviceCache.get(serviceName);
    }
    
    /**
     * 移除服务缓存
     * @param serviceName 服务名
     */
    public void removeServiceCache(String serviceName) {
        serviceCache.remove(serviceName);
    }
    
    /**
     * 检查服务是否在缓存中
     * @param serviceName 服务名
     * @return 是否存在
     */
    public boolean containsService(String serviceName) {
        return serviceCache.containsKey(serviceName);
    }
}