package com.example.docflow.workflow.service;

import com.example.docflow.document.model.Document;
import com.example.docflow.document.model.DocumentStatus;
import com.example.docflow.document.service.DocumentService;
import com.example.docflow.history.model.DocumentAction;
import com.example.docflow.history.service.DocumentHistoryService;
import com.example.docflow.notification.service.NotificationService;
import com.example.docflow.user.model.User;
import com.example.docflow.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WorkflowService {

    private final DocumentService documentService;
    private final DocumentHistoryService historyService;
    private final NotificationService notificationService;
    private final UserService userService;

    public WorkflowService(DocumentService documentService,
                           DocumentHistoryService historyService,
                           NotificationService notificationService,
                           UserService userService) {
        this.documentService = documentService;
        this.historyService = historyService;
        this.notificationService = notificationService;
        this.userService = userService;
    }

    public Document approve(Long documentId, User actor, String remark) {
        Document document = documentService.require(documentId);
        documentService.changeStatus(document, DocumentStatus.APPROVED);
        historyService.record(document, actor, DocumentAction.APPROVED, remark, document.getCreatedBy());
        if (document.getCreatedBy() != null && !document.getCreatedBy().getId().equals(actor.getId())) {
            notificationService.notify(document.getCreatedBy(),
                    "Văn bản " + document.getReferenceNumber() + " đã được phê duyệt");
        }
        return document;
    }

    public Document reject(Long documentId, User actor, String remark) {
        Document document = documentService.require(documentId);
        documentService.changeStatus(document, DocumentStatus.REJECTED);
        historyService.record(document, actor, DocumentAction.REJECTED, remark, document.getCreatedBy());
        if (document.getCreatedBy() != null && !document.getCreatedBy().getId().equals(actor.getId())) {
            notificationService.notify(document.getCreatedBy(),
                    "Văn bản " + document.getReferenceNumber() + " đã bị từ chối");
        }
        return document;
    }

    public Document forward(Long documentId, User actor, Long targetUserId, String remark) {
        if (targetUserId == null) {
            throw new IllegalStateException("Target user must be specified when forwarding");
        }
        Document document = documentService.require(documentId);
        User target = userService.require(targetUserId);
        documentService.changeAssignee(document, target);
        documentService.changeStatus(document, DocumentStatus.IN_PROGRESS);
        historyService.record(document, actor, DocumentAction.FORWARDED, remark, target);
        notificationService.notify(target,
                "Bạn được chuyển xử lý văn bản " + document.getReferenceNumber());
        return document;
    }
}
