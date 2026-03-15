package com.enterprise.rag.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 查询日志实体
 */
@Entity
@Table(name = "query_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String query;
    
    @Column(name = "user_id")
    private String userId;
    
    @Column(name = "response_time_ms")
    private Long responseTimeMs;
    
    @Column(name = "documents_retrieved")
    private Integer documentsRetrieved;
    
    @Column(name = "use_rerank")
    private Boolean useRerank;
    
    @Column(name = "use_graphrag")
    private Boolean useGraphRAG;
    
    @Column(columnDefinition = "TEXT")
    private String answer;
    
    @Column(name = "user_feedback")
    private Integer userFeedback; // 1-5 评分
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
