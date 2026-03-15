package com.enterprise.rag.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 检索服务响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetrievalResponse {
    
    private List<RetrievedDocument> documents;
    private Long retrievalTimeMs;
    private String retrievalMethod; // "bm25", "vector", "hybrid"
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RetrievedDocument {
        private String id;
        private String content;
        private Double bm25Score;
        private Double vectorScore;
        private Double combinedScore;
        private Map<String, Object> metadata;
    }
}
