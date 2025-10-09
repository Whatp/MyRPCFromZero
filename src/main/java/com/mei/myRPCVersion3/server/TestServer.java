package com.mei.myRPCVersion3.server;


import com.mei.myRPCVersion3.service.BlogService;
import com.mei.myRPCVersion3.service.BlogServiceImpl;
import com.mei.myRPCVersion3.service.UserService;
import com.mei.myRPCVersion3.service.UserServiceImpl;

public class TestServer {
    public static void main(String[] args) {
        UserService userService = new UserServiceImpl();
        BlogService blogService = new BlogServiceImpl();

//        Map<String, Object> serviceProvide = new HashMap<>();
//        serviceProvide.put("com.mei.myRPCVersion2.service.UserService",userService);
//        serviceProvide.put("com.mei.myRPCVersion2.service.BlogService",blogService);
        ServiceProvider serviceProvider = new ServiceProvider();
        serviceProvider.provideServiceInterface(userService);
        serviceProvider.provideServiceInterface(blogService);

        RPCServer RPCServer = new NettyRPCServer(serviceProvider);
        RPCServer.start(8899);
    }
}