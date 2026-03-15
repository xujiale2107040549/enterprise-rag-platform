package com.enterprise.rag.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 重排服务响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RerankResponse {
    
    private List<RerankedDocument> documents;
    private Long rerankTimeMs;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RerankedDocument {
        private String id;
        private String content;
        private Double score;
        private Integer rank;
    }
}
