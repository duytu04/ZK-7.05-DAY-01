package com.example.docflow.attachment.repo;

import com.example.docflow.attachment.model.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    List<Attachment> findByDocumentId(Long documentId);
}
