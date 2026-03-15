package com.enterprise.rag.service;

import com.enterprise.rag.client.*;
import com.enterprise.rag.dto.*;
import com.enterprise.rag.entity.QueryLog;
import com.enterprise.rag.repository.QueryLogRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 查询编排服务
 * 
 * 协调各个 Python AI 服务，完成完整的 RAG 查询流程：
 * 1. 混合检索 (BM25 + 向量)
 * 2. 重排 (可选)
 * 3. GraphRAG 增强 (可选)
 * 4. LLM 生成答案
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QueryOrchestrator {
    
    private final RetrievalServiceClient retrievalClient;
    private final RerankServiceClient rerankClient;
    private final GraphRAGServiceClient graphRAGClient;
    private final LLMServiceClient llmClient;
    private final QueryLogRepository queryLogRepository;
    
    /**
     * 执行查询
     */
    public QueryResponse query(QueryRequest request) {
        long startTime = System.currentTimeMillis();
        
        log.info("开始处理查询: {}", request.getQuery());
        
        try {
            // 1. 混合检索
            RetrievalResponse retrievalResult = retrieve(request);
            List<RetrievalResponse.RetrievedDocument> documents = retrievalResult.getDocuments();
            
            // 2. 重排 (可选)
            Integer rerankTimeMs = null;
            if (Boolean.TRUE.equals(request.getUseRerank()) && !documents.isEmpty()) {
                long rerankStart = System.currentTimeMillis();
                documents = rerank(request.getQuery(), documents, request.getTopK());
                rerankTimeMs = (int) (System.currentTimeMillis() - rerankStart);
            }
            
            // 3. GraphRAG 增强 (可选)
            String graphContext = null;
            Integer graphTimeMs = null;
            if (Boolean.TRUE.equals(request.getUseGraphRAG())) {
                long graphStart = System.currentTimeMillis();
                graphContext = enhanceWithGraph(request.getQuery(), documents);
                graphTimeMs = (int) (System.currentTimeMillis() - graphStart);
            }
            
            // 4. LLM 生成答案
            String answer = generateAnswer(request.getQuery(), documents, graphContext);
            
            // 5. 构建响应
            long totalTime = System.currentTimeMillis() - startTime;
            
            QueryResponse response = QueryResponse.builder()
                    .answer(answer)
                    .documents(convertToResults(documents))
                    .queryTimeMs(totalTime)
                    .metadata(QueryResponse.QueryMetadata.builder()
                            .reranked(request.getUseRerank())
                            .graphEnhanced(request.getUseGraphRAG())
                            .totalRetrieved(documents.size())
                            .rerankTimeMs(rerankTimeMs)
                            .graphTimeMs(graphTimeMs)
                            .build())
                    .build();
            
            // 6. 保存查询日志
            saveQueryLog(request, response, totalTime);
            
            log.info("查询处理完成，耗时: {}ms", totalTime);
            return response;
            
        } catch (Exception e) {
            log.error("查询处理失败", e);
            throw new RuntimeException("查询处理失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 混合检索
     */
    @CircuitBreaker(name = "retrievalService", fallbackMethod = "retrieveFallback")
    private RetrievalResponse retrieve(QueryRequest request) {
        RetrievalServiceClient.RetrievalRequest retrievalRequest = 
                new RetrievalServiceClient.RetrievalRequest(
                        request.getQuery(),
                        request.getTopK() * 2, // 多检索一些，给重排留余量
                        "hybrid",
                        request.getFilters()
                );
        return retrievalClient.retrieve(retrievalRequest);
    }
    
    /**
     * 检索服务降级
     */
    private RetrievalResponse retrieveFallback(QueryRequest request, Throwable t) {
        log.error("检索服务不可用，启用降级", t);
        return RetrievalResponse.builder()
                .documents(Collections.emptyList())
                .retrievalTimeMs(0L)
                .retrievalMethod("fallback")
                .build();
    }
    
    /**
     * 重排
     */
    @CircuitBreaker(name = "rerankService", fallbackMethod = "rerankFallback")
    private List<RetrievalResponse.RetrievedDocument> rerank(
            String query,
            List<RetrievalResponse.RetrievedDocument> documents,
            int topK
    ) {
        List<RerankServiceClient.Document> rerankDocs = documents.stream()
                .map(d -> new RerankServiceClient.Document(d.getId(), d.getContent()))
                .collect(Collectors.toList());
        
        RerankServiceClient.RerankRequest rerankRequest = 
                new RerankServiceClient.RerankRequest(query, rerankDocs, topK);
        
        RerankResponse response = rerankClient.rerank(rerankRequest);
        
        // 合并重排分数
        Map<String, Double> rerankScores = response.getDocuments().stream()
                .collect(Collectors.toMap(
                        RerankResponse.RerankedDocument::getId,
                        RerankResponse.RerankedDocument::getScore
                ));
        
        return documents.stream()
                .filter(d -> rerankScores.containsKey(d.getId()))
                .peek(d -> d.setCombinedScore(rerankScores.get(d.getId())))
                .sorted(Comparator.comparingDouble(RetrievalResponse.RetrievedDocument::getCombinedScore).reversed())
                .limit(topK)
                .collect(Collectors.toList());
    }
    
    /**
     * 重排服务降级
     */
    private List<RetrievalResponse.RetrievedDocument> rerankFallback(
            String query,
            List<RetrievalResponse.RetrievedDocument> documents,
            int topK,
            Throwable t
    ) {
        log.warn("重排服务不可用，使用原始排序", t);
        return documents.stream().limit(topK).collect(Collectors.toList());
    }
    
    /**
     * GraphRAG 增强
     */
    private String enhanceWithGraph(String query, List<RetrievalResponse.RetrievedDocument> documents) {
        try {
            List<String> docIds = documents.stream()
                    .map(RetrievalResponse.RetrievedDocument::getId)
                    .collect(Collectors.toList());
            
            GraphRAGServiceClient.GraphEnhanceRequest request = 
                    new GraphRAGServiceClient.GraphEnhanceRequest(query, docIds);
            
            GraphRAGServiceClient.GraphEnhanceResponse response = graphRAGClient.enhance(request);
            return response.enhancedContext();
        } catch (Exception e) {
            log.warn("GraphRAG 增强失败", e);
            return null;
        }
    }
    
    /**
     * LLM 生成答案
     */
    private String generateAnswer(
            String query,
            List<RetrievalResponse.RetrievedDocument> documents,
            String graphContext
    ) {
        List<LLMServiceClient.ContextDocument> context = documents.stream()
                .map(d -> new LLMServiceClient.ContextDocument(d.getId(), d.getContent(), d.getCombinedScore()))
                .collect(Collectors.toList());
        
        String systemPrompt = buildSystemPrompt(graphContext);
        
        LLMServiceClient.GenerateRequest request = new LLMServiceClient.GenerateRequest(
                query,
                context,
                systemPrompt,
                0.7,
                2048
        );
        
        LLMServiceClient.GenerateResponse response = llmClient.generate(request);
        return response.answer();
    }
    
    /**
     * 构建系统提示词
     */
    private String buildSystemPrompt(String graphContext) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的知识库问答助手。请基于提供的上下文信息回答用户问题。\n");
        prompt.append("要求：\n");
        prompt.append("1. 只使用上下文中的信息回答\n");
        prompt.append("2. 如果上下文中没有相关信息，请明确说明\n");
        prompt.append("3. 回答要准确、简洁、有条理\n");
        
        if (graphContext != null && !graphContext.isEmpty()) {
            prompt.append("\n相关知识图谱信息：\n");
            prompt.append(graphContext);
        }
        
        return prompt.toString();
    }
    
    /**
     * 转换为响应格式
     */
    private List<QueryResponse.DocumentResult> convertToResults(
            List<RetrievalResponse.RetrievedDocument> documents
    ) {
        return documents.stream()
                .map(d -> QueryResponse.DocumentResult.builder()
                        .id(d.getId())
                        .content(d.getContent())
                        .score(d.getCombinedScore())
                        .metadata(d.getMetadata())
                        .build())
                .collect(Collectors.toList());
    }
    
    /**
     * 保存查询日志
     */
    private void saveQueryLog(QueryRequest request, QueryResponse response, Long totalTime) {
        QueryLog log = QueryLog.builder()
                .query(request.getQuery())
                .userId(request.getUserId())
                .responseTimeMs(totalTime)
                .documentsRetrieved(response.getDocuments().size())
                .useRerank(request.getUseRerank())
                .useGraphRAG(request.getUseGraphRAG())
                .answer(response.getAnswer())
                .build();
        
        queryLogRepository.save(log);
    }
}
