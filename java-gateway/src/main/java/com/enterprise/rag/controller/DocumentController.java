package com.enterprise.rag.controller;

import com.enterprise.rag.dto.DocumentRequest;
import com.enterprise.rag.entity.Document;
import com.enterprise.rag.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 文档管理控制器
 */
@Tag(name = "Document API", description = "文档管理接口")
@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {
    
    private final DocumentService documentService;
    
    @Operation(summary = "批量索引文档", description = "批量添加文档到知识库")
    @PostMapping("/batch")
    public ResponseEntity<Map<String, Object>> indexDocuments(@RequestBody List<DocumentRequest> requests) {
        List<Document> documents = documentService.indexDocuments(requests);
        return ResponseEntity.ok(Map.of(
                "indexed", documents.size(),
                "message", "成功索引 " + documents.size() + " 个文档"
        ));
    }
    
    @Operation(summary = "添加单个文档", description = "添加单个文档到知识库")
    @PostMapping
    public ResponseEntity<Document> addDocument(@RequestBody DocumentRequest request) {
        Document doc = documentService.indexDocuments(List.of(request)).get(0);
        return ResponseEntity.ok(doc);
    }
    
    @Operation(summary = "获取文档", description = "根据 ID 获取文档详情")
    @GetMapping("/{docId}")
    public ResponseEntity<Document> getDocument(@PathVariable String docId) {
        return documentService.getDocument(docId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(summary = "删除文档", description = "从知识库删除文档")
    @DeleteMapping("/{docId}")
    public ResponseEntity<Map<String, String>> deleteDocument(@PathVariable String docId) {
        documentService.deleteDocument(docId);
        return ResponseEntity.ok(Map.of("message", "文档已删除: " + docId));
    }
    
    @Operation(summary = "批量删除文档", description = "批量删除文档")
    @DeleteMapping("/batch")
    public ResponseEntity<Map<String, String>> deleteDocuments(@RequestBody List<String> docIds) {
        documentService.deleteDocuments(docIds);
        return ResponseEntity.ok(Map.of("message", "已删除 " + docIds.size() + " 个文档"));
    }
    
    @Operation(summary = "文档统计", description = "获取知识库统计信息")
    @GetMapping("/stats")
    public ResponseEntity<DocumentService.DocumentStats> getStats() {
        return ResponseEntity.ok(documentService.getStats());
    }
}
