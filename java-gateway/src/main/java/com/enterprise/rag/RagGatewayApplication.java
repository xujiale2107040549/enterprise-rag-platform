package com.enterprise.rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Enterprise RAG Gateway Application
 * 
 * Java 网关服务，负责：
 * - API 路由和鉴权
 * - 请求编排和结果聚合
 * - 调用 Python AI 服务
 * 
 * @author xujiale
 */
@SpringBootApplication
@EnableFeignClients
public class RagGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(RagGatewayApplication.class, args);
    }
}
