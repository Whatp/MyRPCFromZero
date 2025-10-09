package com.mei.myRPCVersion7.register;

import com.mei.myRPCVersion7.client.ServiceCache;
import com.mei.myRPCVersion7.loadbalance.LoadBalance;
import com.mei.myRPCVersion7.loadbalance.RandomLoadBalance;
import org.apache.curator.RetryPolicy;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.cache.ChildData;
import org.apache.curator.framework.recipes.cache.PathChildrenCache;
import org.apache.curator.framework.recipes.cache.PathChildrenCacheListener;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.zookeeper.CreateMode;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

public class ZkServiceRegister implements ServiceRegister {
    // curator 提供的zookeeper客户端
    private CuratorFramework client;
    // zookeeper根路径节点
    private static final String ROOT_PATH = "MyRPC";
    // 初始化负载均衡器， 这里用的是随机， 一般通过构造函数传入
    private LoadBalance loadBalance = new RandomLoadBalance();
    // 客户端服务缓存
    private ServiceCache serviceCache;

    // 这里负责zookeeper客户端的初始化，并与zookeeper服务端建立连接
    public ZkServiceRegister(){
        this.serviceCache = new ServiceCache();
        // 指数时间重试
        RetryPolicy policy = new ExponentialBackoffRetry(1000, 3);
        // zookeeper的地址固定，不管是服务提供者还是，消费者都要与之建立连接
        // sessionTimeoutMs 与 zoo.cfg中的tickTime 有关系，
        // zk还会根据minSessionTimeout与maxSessionTimeout两个参数重新调整最后的超时值。默认分别为tickTime 的2倍和20倍
        // 使用心跳监听状态
        this.client = CuratorFrameworkFactory.builder().connectString("127.0.0.1:2181")
                .sessionTimeoutMs(40000).retryPolicy(policy).namespace(ROOT_PATH).build();
        this.client.start();
        System.out.println("zookeeper 连接成功");
    }

    @Override
    public void register(String serviceName, InetSocketAddress serverAddress){
        try {
            // serviceName创建成永久节点，服务提供者下线时，不删服务名，只删地址
            if(client.checkExists().forPath("/" + serviceName) == null){
                client.create().creatingParentsIfNeeded().withMode(CreateMode.PERSISTENT).forPath("/" + serviceName);
            }
            // 路径地址，一个/代表一个节点
            String path = "/" + serviceName +"/"+ getServiceAddress(serverAddress);
            // 临时节点，服务器下线就删除节点
            client.create().creatingParentsIfNeeded().withMode(CreateMode.EPHEMERAL).forPath(path);
        } catch (Exception e) {
            System.out.println("此服务已存在");
        }
    }
    
    // 根据服务名返回地址,服务发现
    @Override
    public InetSocketAddress serviceDiscovery(String serviceName) {
        try {
            // 先从缓存中获取
            if (serviceCache.containsService(serviceName)) {
                List<InetSocketAddress> addresses = serviceCache.getServiceAddresses(serviceName);
                if (addresses != null && !addresses.isEmpty()) {
                    // 负载均衡选择器，选择一个
                    String addressStr = loadBalance.balance(toStringList(addresses));
                    return parseAddress(addressStr);
                }
            }
            
            // 缓存中没有，从zookeeper获取
            List<String> strings = client.getChildren().forPath("/" + serviceName);
            // 缓存服务地址列表
            List<InetSocketAddress> addresses = new ArrayList<>();
            for (String str : strings) {
                addresses.add(parseAddress(str));
            }
            serviceCache.updateServiceCache(serviceName, addresses);
            
            // 负载均衡选择器，选择一个
            String string = loadBalance.balance(strings);
            return parseAddress(string);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // 监听zookeeper节点变化
    public void listenServiceChanges(String serviceName) {
        try {
            PathChildrenCache pathChildrenCache = new PathChildrenCache(client, "/" + serviceName, true);
            PathChildrenCacheListener listener = (curatorFramework, pathChildrenCacheEvent) -> {
                switch (pathChildrenCacheEvent.getType()) {
                    case CHILD_ADDED:
                        System.out.println("监听到节点添加事件");
                        updateServiceCache(serviceName);
                        break;
                    case CHILD_REMOVED:
                        System.out.println("监听到节点移除事件");
                        updateServiceCache(serviceName);
                        break;
                    case CHILD_UPDATED:
                        System.out.println("监听到节点更新事件");
                        updateServiceCache(serviceName);
                        break;
                    default:
                        break;
                }
            };
            pathChildrenCache.getListenable().addListener(listener);
            pathChildrenCache.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // 更新服务缓存
    private void updateServiceCache(String serviceName) {
        try {
            List<String> strings = client.getChildren().forPath("/" + serviceName);
            List<InetSocketAddress> addresses = new ArrayList<>();
            for (String str : strings) {
                addresses.add(parseAddress(str));
            }
            serviceCache.updateServiceCache(serviceName, addresses);
            System.out.println("更新服务缓存: " + serviceName + ", 地址列表: " + strings);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // 将InetSocketAddress列表转换为字符串列表
    private List<String> toStringList(List<InetSocketAddress> addresses) {
        List<String> result = new ArrayList<>();
        for (InetSocketAddress address : addresses) {
            result.add(getServiceAddress(address));
        }
        return result;
    }

    // 地址 -> XXX.XXX.XXX.XXX:port 字符串
    private String getServiceAddress(InetSocketAddress serverAddress) {
        return serverAddress.getHostName() +
                ":" +
                serverAddress.getPort();
    }
    // 字符串解析为地址
    private InetSocketAddress parseAddress(String address) {
        String[] result = address.split(":");
        return new InetSocketAddress(result[0], Integer.parseInt(result[1]));
    }
    
    // 获取服务缓存
    public ServiceCache getServiceCache() {
        return serviceCache;
    }
}