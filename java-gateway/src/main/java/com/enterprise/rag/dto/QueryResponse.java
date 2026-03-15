package com.enterprise.rag.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 查询响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryResponse {
    
    private String answer;
    
    private List<DocumentResult> documents;
    
    private Long queryTimeMs;
    
    private QueryMetadata metadata;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentResult {
        private String id;
        private String content;
        private Double score;
        private String source;
        private Map<String, Object> metadata;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QueryMetadata {
        private Boolean reranked;
        private Boolean graphEnhanced;
        private Integer totalRetrieved;
        private Integer rerankTimeMs;
        private Integer graphTimeMs;
    }
}
