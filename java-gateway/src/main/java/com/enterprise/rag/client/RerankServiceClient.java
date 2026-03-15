package com.enterprise.rag.client;

import com.enterprise.rag.dto.RerankResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 重排服务客户端
 */
@FeignClient(
    name = "rerank-service",
    url = "${ai-services.rerank.url:http://localhost:8002}"
)
public interface RerankServiceClient {
    
    /**
     * 重排文档
     */
    @PostMapping("/api/v1/rerank")
    RerankResponse rerank(@RequestBody RerankRequest request);
    
    /**
     * 重排请求
     */
    record RerankRequest(
        String query,
        List<Document> documents,
        Integer topK
    ) {}
    
    record Document(
        String id,
        String content
    ) {}
}
