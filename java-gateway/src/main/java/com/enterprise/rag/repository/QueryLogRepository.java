package com.enterprise.rag.repository;

import com.enterprise.rag.entity.QueryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface QueryLogRepository extends JpaRepository<QueryLog, String> {
    
    List<QueryLog> findByUserId(String userId);
    
    List<QueryLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT AVG(q.responseTimeMs) FROM QueryLog q WHERE q.createdAt >= :since")
    Double getAverageResponseTime(LocalDateTime since);
    
    @Query("SELECT COUNT(q) FROM QueryLog q WHERE q.createdAt >= :since")
    Long countQueriesSince(LocalDateTime since);
    
    @Query("SELECT AVG(q.userFeedback) FROM QueryLog q WHERE q.userFeedback IS NOT NULL AND q.createdAt >= :since")
    Double getAverageUserFeedback(LocalDateTime since);
}
