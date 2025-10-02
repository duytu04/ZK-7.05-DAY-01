package com.example.docflow.history.repo;

import com.example.docflow.history.model.DocumentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentHistoryRepository extends JpaRepository<DocumentHistory, Long> {

    List<DocumentHistory> findByDocumentIdOrderByActionAtAsc(Long documentId);
}
