package com.enterprise.rag.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * GraphRAG 服务客户端
 */
@FeignClient(
    name = "graphrag-service",
    url = "${ai-services.graphrag.url:http://localhost:8003}"
)
public interface GraphRAGServiceClient {
    
    /**
     * 图增强检索
     */
    @PostMapping("/api/v1/graph/enhance")
    GraphEnhanceResponse enhance(@RequestBody GraphEnhanceRequest request);
    
    /**
     * 构建知识图谱
     */
    @PostMapping("/api/v1/graph/build")
    BuildGraphResponse buildGraph(@RequestBody BuildGraphRequest request);
    
    record GraphEnhanceRequest(
        String query,
        List<String> documentIds
    ) {}
    
    record GraphEnhanceResponse(
        List<EntityInfo> entities,
        List<RelationInfo> relations,
        String enhancedContext,
        Long graphTimeMs
    ) {}
    
    record EntityInfo(
        String id,
        String name,
        String type,
        Double relevance
    ) {}
    
    record RelationInfo(
        String source,
        String target,
        String type
    ) {}
    
    record BuildGraphRequest(
        List<DocumentInfo> documents
    ) {}
    
    record BuildGraphResponse(
        Integer entityCount,
        Integer relationCount,
        Long buildTimeMs
    ) {}
    
    record DocumentInfo(
        String id,
        String content
    ) {}
}
