package com.enterprise.rag.repository;

import com.enterprise.rag.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, String> {
    
    Optional<Document> findByDocId(String docId);
    
    void deleteByDocId(String docId);
    
    long countByVectorIndexedTrue();
    
    long countByFulltextIndexedTrue();
}
