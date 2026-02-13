package com.fan.example.consumer;

import com.fan.example.common.model.User;
import com.fan.example.common.service.UserService;
import com.fan.fanrpc.proxy.ServiceProxyFactory;
/**
 * 简易服务消费者示例
 */
public class EasyConsumerExample {
    public static void main(String[] args) {
        UserService userService = ServiceProxyFactory.getProxy(UserService.class);
        User user = new User();
        user.setName("fan");
        // 调用
        User newUser = userService.getUser(user);
        if (newUser != null) {
            System.out.println(newUser.getName());
        } else {
            System.out.println("user == null");
        }
    }
}