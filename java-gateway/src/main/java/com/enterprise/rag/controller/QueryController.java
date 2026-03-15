package com.enterprise.rag.controller;

import com.enterprise.rag.dto.QueryRequest;
import com.enterprise.rag.dto.QueryResponse;
import com.enterprise.rag.service.QueryOrchestrator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 查询控制器
 */
@Tag(name = "Query API", description = "知识库问答接口")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class QueryController {
    
    private final QueryOrchestrator queryOrchestrator;
    
    @Operation(summary = "知识库问答", description = "对知识库进行问答查询")
    @PostMapping("/query")
    public ResponseEntity<QueryResponse> query(@Valid @RequestBody QueryRequest request) {
        QueryResponse response = queryOrchestrator.query(request);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "快速查询", description = "简化版查询接口，使用默认参数")
    @GetMapping("/query")
    public ResponseEntity<QueryResponse> quickQuery(
            @RequestParam String q,
            @RequestParam(defaultValue = "5") Integer topK
    ) {
        QueryRequest request = QueryRequest.builder()
                .query(q)
                .topK(topK)
                .useRerank(true)
                .useGraphRAG(false)
                .build();
        
        QueryResponse response = queryOrchestrator.query(request);
        return ResponseEntity.ok(response);
    }
}
