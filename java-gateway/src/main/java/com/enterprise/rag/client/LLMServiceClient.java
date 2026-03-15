package com.enterprise.rag.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * LLM 生成服务客户端
 */
@FeignClient(
    name = "llm-service",
    url = "${ai-services.llm.url:http://localhost:8004}"
)
public interface LLMServiceClient {
    
    /**
     * 生成答案
     */
    @PostMapping("/api/v1/generate")
    GenerateResponse generate(@RequestBody GenerateRequest request);
    
    record GenerateRequest(
        String query,
        List<ContextDocument> context,
        String systemPrompt,
        Double temperature,
        Integer maxTokens
    ) {}
    
    record ContextDocument(
        String id,
        String content,
        Double score
    ) {}
    
    record GenerateResponse(
        String answer,
        Integer tokensUsed,
        Long generationTimeMs
    ) {}
}
