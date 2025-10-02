package com.example.docflow.document.repo;

import com.example.docflow.document.model.Document;
import com.example.docflow.document.model.DocumentStatus;
import com.example.docflow.document.model.DocumentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    @Query("""
            select d from Document d
            where (:type is null or d.type = :type)
              and (:status is null or d.status = :status)
              and (:assigneeId is null or d.currentAssignee.id = :assigneeId)
              and (
                :keyword is null or :keyword = '' or
                lower(d.title) like lower(concat('%', :keyword, '%')) or
                lower(d.content) like lower(concat('%', :keyword, '%')) or
                lower(d.referenceNumber) like lower(concat('%', :keyword, '%'))
              )
            order by d.createdAt desc
            """)
    Page<Document> search(@Param("type") DocumentType type,
                          @Param("status") DocumentStatus status,
                          @Param("assigneeId") Long assigneeId,
                          @Param("keyword") String keyword,
                          Pageable pageable);

    long countByType(DocumentType type);

    long countByStatus(DocumentStatus status);
}
