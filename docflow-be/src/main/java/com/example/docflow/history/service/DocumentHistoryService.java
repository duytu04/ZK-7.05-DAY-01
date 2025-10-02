package com.example.docflow.history.service;

import com.example.docflow.document.model.Document;
import com.example.docflow.history.model.DocumentAction;
import com.example.docflow.history.model.DocumentHistory;
import com.example.docflow.history.repo.DocumentHistoryRepository;
import com.example.docflow.user.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DocumentHistoryService {

    private final DocumentHistoryRepository historyRepository;

    public DocumentHistoryService(DocumentHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public DocumentHistory record(Document document, User actor, DocumentAction action, String remark, User targetUser) {
        DocumentHistory history = new DocumentHistory();
        history.setDocument(document);
        history.setActor(actor);
        history.setAction(action);
        history.setRemark(remark);
        history.setTargetUser(targetUser);
        return historyRepository.save(history);
    }

    @Transactional(readOnly = true)
    public List<DocumentHistory> findTimeline(Long documentId) {
        return historyRepository.findByDocumentIdOrderByActionAtAsc(documentId);
    }
}
