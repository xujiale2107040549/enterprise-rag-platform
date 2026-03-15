package com.enterprise.rag.client;

import com.enterprise.rag.dto.RetrievalResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 检索服务客户端
 */
@FeignClient(
    name = "retrieval-service",
    url = "${ai-services.retrieval.url:http://localhost:8001}"
)
public interface RetrievalServiceClient {
    
    /**
     * 混合检索
     */
    @PostMapping("/api/v1/retrieve")
    RetrievalResponse retrieve(@RequestBody RetrievalRequest request);
    
    /**
     * 检索请求
     */
    record RetrievalRequest(
        String query,
        Integer topK,
        String method, // "bm25", "vector", "hybrid"
        Map<String, Object> filters
    ) {}
}
