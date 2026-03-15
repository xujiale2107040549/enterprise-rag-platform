package com.enterprise.rag.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 查询请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryRequest {
    
    @NotBlank(message = "查询内容不能为空")
    private String query;
    
    private String userId;
    
    @Min(value = 1, message = "topK 最小为 1")
    @Max(value = 50, message = "topK 最大为 50")
    @Builder.Default
    private Integer topK = 10;
    
    @Builder.Default
    private Boolean useRerank = true;
    
    @Builder.Default
    private Boolean useGraphRAG = false;
    
    private Map<String, Object> filters;
}
