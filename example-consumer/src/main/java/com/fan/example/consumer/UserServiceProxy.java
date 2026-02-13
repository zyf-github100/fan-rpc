package com.fan.example.consumer;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.fan.example.common.model.User;
import com.fan.example.common.service.UserService;
import com.fan.fanrpc.model.RpcRequest;
import com.fan.fanrpc.model.RpcResponse;
import com.fan.fanrpc.serializer.JdkSerializer;
import com.fan.fanrpc.serializer.Serializer;

import java.io.IOException;

/**
 * 静态代理
 */
public class UserServiceProxy implements UserService {

    @Override
    public User getUser(User user) {
        // 指定序列化器
        Serializer serializer = new JdkSerializer();

        // 构建RPC请求对象
        RpcRequest rpcRequest = RpcRequest.builder()
                .serviceName(UserService.class.getName())
                .methodName("getUser")
                .parameterTypes(new Class[]{User.class})
                .args(new Object[]{user})
                .build();

        try {
            // 序列化RPC请求
            byte[] bodyBytes = serializer.serialize(rpcRequest);

            // 发送HTTP POST请求到RPC服务端（补充完整地址和端口）
            try (HttpResponse httpResponse = HttpRequest.post("http://localhost:8080") // 修复1：补全URL和端口
                    .body(bodyBytes) // 修复2：修正链式调用语法
                    .execute()) {

                // 获取响应字节数组
                byte[] result = httpResponse.bodyBytes();
                // 反序列化响应（修复3：补全RpcResponse.class）
                RpcResponse rpcResponse = serializer.deserialize(result, RpcResponse.class);
                // 返回业务数据
                return (User) rpcResponse.getData();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 异常时返回null
        return null;
    }
}
