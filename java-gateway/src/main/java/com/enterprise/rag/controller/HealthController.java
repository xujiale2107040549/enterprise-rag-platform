package com.enterprise.rag.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 健康检查控制器
 */
@Tag(name = "Health API", description = "系统健康检查接口")
@RestController
@RequestMapping("/api/v1")
public class HealthController {
    
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "healthy",
                "service", "rag-gateway",
                "timestamp", LocalDateTime.now()
        );
    }
    
    @Operation(summary = "系统信息", description = "获取系统信息")
    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "name", "Enterprise RAG Platform",
                "version", "1.0.0",
                "description", "企业级知识库问答系统",
                "components", Map.of(
                        "gateway", "Java Spring Boot",
                        "retrieval", "Python FastAPI",
                        "rerank", "Python FastAPI",
                        "graphrag", "Python FastAPI"
                )
        );
    }
}
