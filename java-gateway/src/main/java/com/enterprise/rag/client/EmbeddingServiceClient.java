package com.enterprise.rag.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * 嵌入服务客户端
 */
@FeignClient(
    name = "embedding-service",
    url = "${ai-services.embedding.url:http://localhost:8004}"
)
public interface EmbeddingServiceClient {
    
    /**
     * 批量生成嵌入向量
     */
    @PostMapping("/api/v1/embed/batch")
    EmbeddingResponse embedBatch(@RequestBody EmbeddingRequest request);
    
    record EmbeddingRequest(
        List<String> texts,
        String model
    ) {}
    
    record EmbeddingResponse(
        List<float[]> embeddings,
        String model,
        Integer dimension,
        Long embeddingTimeMs
    ) {}
}
