package com.enterprise.rag.service;

import com.enterprise.rag.client.EmbeddingServiceClient;
import com.enterprise.rag.client.RetrievalServiceClient;
import com.enterprise.rag.dto.DocumentRequest;
import com.enterprise.rag.entity.Document;
import com.enterprise.rag.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 文档管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {
    
    private final DocumentRepository documentRepository;
    private final EmbeddingServiceClient embeddingClient;
    private final RetrievalServiceClient retrievalClient;
    
    /**
     * 批量索引文档
     */
    @Transactional
    public List<Document> indexDocuments(List<DocumentRequest> requests) {
        log.info("开始索引 {} 个文档", requests.size());
        
        List<Document> documents = requests.stream()
                .map(this::convertToEntity)
                .collect(Collectors.toList());
        
        // 保存到数据库
        documents = documentRepository.saveAll(documents);
        
        // TODO: 调用 Python 服务进行向量索引
        
        log.info("文档索引完成");
        return documents;
    }
    
    /**
     * 获取文档
     */
    public Optional<Document> getDocument(String docId) {
        return documentRepository.findByDocId(docId);
    }
    
    /**
     * 删除文档
     */
    @Transactional
    public void deleteDocument(String docId) {
        documentRepository.findByDocId(docId).ifPresent(doc -> {
            // TODO: 从向量库删除
            documentRepository.delete(doc);
            log.info("文档已删除: {}", docId);
        });
    }
    
    /**
     * 批量删除文档
     */
    @Transactional
    public void deleteDocuments(List<String> docIds) {
        docIds.forEach(this::deleteDocument);
    }
    
    /**
     * 统计信息
     */
    public DocumentStats getStats() {
        long total = documentRepository.count();
        long vectorIndexed = documentRepository.countByVectorIndexedTrue();
        long fulltextIndexed = documentRepository.countByFulltextIndexedTrue();
        
        return new DocumentStats(total, vectorIndexed, fulltextIndexed);
    }
    
    public record DocumentStats(long totalDocuments, long vectorIndexed, long fulltextIndexed) {}
    
    private Document convertToEntity(DocumentRequest request) {
        return Document.builder()
                .docId(request.getId() != null ? request.getId() : UUID.randomUUID().toString())
                .content(request.getContent())
                .metadata(request.getMetadata())
                .build();
    }
}
