package com.fan.fanrpc.proxy;


import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.fan.fanrpc.model.RpcRequest;
import com.fan.fanrpc.model.RpcResponse;
import com.fan.fanrpc.serializer.JdkSerializer;
import com.fan.fanrpc.serializer.Serializer;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

/**
 * 服务代理（JDK 动态代理）
 */
public class ServiceProxy implements InvocationHandler {

    /**
     * 调用代理方法（核心：将方法调用转为RPC请求）
     *
     * @param proxy  代理对象
     * @param method 被调用的方法
     * @param args   方法参数
     * @return 远程方法调用结果
     * @throws Throwable 调用过程中出现的异常
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 指定序列化器（JDK序列化）
        Serializer serializer = new JdkSerializer();

        // 构造RPC请求对象（从方法元数据中提取关键信息）
        RpcRequest rpcRequest = RpcRequest.builder()
                .serviceName(method.getDeclaringClass().getName())
                .methodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args)
                .build();

        try {
            // 序列化RPC请求对象为字节数组
            byte[] bodyBytes = serializer.serialize(rpcRequest);

            // 发送HTTP POST请求到RPC服务端（补全地址和端口，todo标注保留）
            // todo 注意，这里地址被硬编码了（需要使用注册中心和服务发现机制解决）
            try (HttpResponse httpResponse = HttpRequest.post("http://localhost:8080") // 补全URL和端口
                    .body(bodyBytes) // 修复链式调用断裂问题
                    .execute()) {

                // 获取响应字节数组
                byte[] result = httpResponse.bodyBytes();
                // 反序列化响应为RpcResponse对象（补全类名）
                RpcResponse rpcResponse = serializer.deserialize(result, RpcResponse.class);
                // 返回远程方法调用的实际结果
                return rpcResponse.getData();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // 异常时返回null
        return null;
    }
}