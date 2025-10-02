package com.example.docflow.document.service;

import com.example.docflow.attachment.model.Attachment;
import com.example.docflow.attachment.service.AttachmentService;
import com.example.docflow.document.model.Document;
import com.example.docflow.document.model.DocumentStatus;
import com.example.docflow.document.model.DocumentType;
import com.example.docflow.document.repo.DocumentRepository;
import com.example.docflow.document.web.dto.AttachmentDto;
import com.example.docflow.document.web.dto.DocumentDetailResponse;
import com.example.docflow.document.web.dto.DocumentRequest;
import com.example.docflow.document.web.dto.DocumentResponse;
import com.example.docflow.document.web.dto.HistoryDto;
import com.example.docflow.history.model.DocumentAction;
import com.example.docflow.history.model.DocumentHistory;
import com.example.docflow.history.service.DocumentHistoryService;
import com.example.docflow.notification.service.NotificationService;
import com.example.docflow.user.model.User;
import com.example.docflow.user.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final UserService userService;
    private final AttachmentService attachmentService;
    private final DocumentHistoryService historyService;
    private final NotificationService notificationService;

    public DocumentService(DocumentRepository documentRepository,
                           UserService userService,
                           AttachmentService attachmentService,
                           DocumentHistoryService historyService,
                           NotificationService notificationService) {
        this.documentRepository = documentRepository;
        this.userService = userService;
        this.attachmentService = attachmentService;
        this.historyService = historyService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> search(DocumentType type, DocumentStatus status, Long assigneeId, String keyword, Pageable pageable) {
        return documentRepository.search(type, status, assigneeId, keyword, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public DocumentDetailResponse getDetail(Long id) {
        Document document = require(id);
        return toDetail(document);
    }

    public DocumentDetailResponse create(DocumentRequest request, User creator, List<MultipartFile> attachments) {
        validateRequest(request);
        Document document = new Document();
        applyRequest(document, request);
        document.setCreatedBy(creator);
        User assignee = resolveAssignee(request.getAssigneeId());
        document.setCurrentAssignee(assignee != null ? assignee : creator);
        document.setStatus(DocumentStatus.PENDING);
        Document saved = documentRepository.save(document);

        historyService.record(saved, creator, DocumentAction.CREATED, "Document created", assignee);
        if (attachments != null && !attachments.isEmpty()) {
            storeAttachments(saved, attachments);
        }
        if (assignee != null && !assignee.getId().equals(creator.getId())) {
            notificationService.notify(assignee, "Bạn được giao xử lý văn bản " + saved.getReferenceNumber());
        }
        return toDetail(saved);
    }

    public DocumentDetailResponse update(Long id, DocumentRequest request, User actor, List<MultipartFile> attachments) {
        validateRequest(request);
        Document document = require(id);
        applyRequest(document, request);
        User assignee = resolveAssignee(request.getAssigneeId());
        if (assignee != null) {
            document.setCurrentAssignee(assignee);
        }
        Document saved = documentRepository.save(document);
        historyService.record(saved, actor, DocumentAction.UPDATED, "Document updated", assignee);
        if (attachments != null && !attachments.isEmpty()) {
            storeAttachments(saved, attachments);
        }
        if (assignee != null) {
            notificationService.notify(assignee, "Văn bản " + saved.getReferenceNumber() + " đã được cập nhật");
        }
        return toDetail(saved);
    }

    public void changeStatus(Document document, DocumentStatus status) {
        document.setStatus(status);
        documentRepository.save(document);
    }

    public void changeAssignee(Document document, User newAssignee) {
        document.setCurrentAssignee(newAssignee);
        documentRepository.save(document);
    }

    @Transactional(readOnly = true)
    public Document require(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Document not found: " + id));
    }

    private void validateRequest(DocumentRequest request) {
        if (request.getType() == DocumentType.INCOMING && (request.getSender() == null || request.getSender().isBlank())) {
            throw new IllegalStateException("Incoming document must have sender");
        }
        if (request.getType() == DocumentType.OUTGOING && (request.getRecipient() == null || request.getRecipient().isBlank())) {
            throw new IllegalStateException("Outgoing document must have recipient");
        }
    }

    private void applyRequest(Document document, DocumentRequest request) {
        document.setTitle(request.getTitle());
        document.setContent(request.getContent());
        document.setReferenceNumber(request.getReferenceNumber());
        document.setType(request.getType());
        document.setIssuedDate(request.getIssuedDate());
        document.setReceivedDate(request.getReceivedDate());
        document.setSender(request.getSender());
        document.setRecipient(request.getRecipient());
        document.setKeywords(request.getKeywords());
    }

    private void storeAttachments(Document document, List<MultipartFile> files) {
        List<Attachment> stored = new ArrayList<>();
        for (MultipartFile file : files) {
            stored.add(attachmentService.store(document, file));
        }
        document.getAttachments().addAll(stored);
    }

    private User resolveAssignee(Long id) {
        if (id == null) {
            return null;
        }
        return userService.require(id);
    }

    private DocumentResponse toResponse(Document document) {
        DocumentResponse response = new DocumentResponse();
        response.setId(document.getId());
        response.setTitle(document.getTitle());
        response.setReferenceNumber(document.getReferenceNumber());
        response.setType(document.getType());
        response.setStatus(document.getStatus());
        response.setIssuedDate(document.getIssuedDate());
        response.setReceivedDate(document.getReceivedDate());
        response.setCreatedBy(document.getCreatedBy() != null ? document.getCreatedBy().getFullName() : null);
        response.setAssignee(document.getCurrentAssignee() != null ? document.getCurrentAssignee().getFullName() : null);
        response.setCreatedAt(document.getCreatedAt());
        response.setUpdatedAt(document.getUpdatedAt());
        return response;
    }

    private DocumentDetailResponse toDetail(Document document) {
        DocumentDetailResponse response = new DocumentDetailResponse();
        response.setId(document.getId());
        response.setTitle(document.getTitle());
        response.setContent(document.getContent());
        response.setReferenceNumber(document.getReferenceNumber());
        response.setType(document.getType());
        response.setStatus(document.getStatus());
        response.setIssuedDate(document.getIssuedDate());
        response.setReceivedDate(document.getReceivedDate());
        response.setSender(document.getSender());
        response.setRecipient(document.getRecipient());
        response.setKeywords(document.getKeywords());
        response.setCreatedBy(document.getCreatedBy() != null ? document.getCreatedBy().getFullName() : null);
        response.setAssignee(document.getCurrentAssignee() != null ? document.getCurrentAssignee().getFullName() : null);
        response.setCreatedAt(document.getCreatedAt());
        response.setUpdatedAt(document.getUpdatedAt());

        List<AttachmentDto> attachmentDtos = attachmentService.findByDocument(document.getId()).stream()
                .map(this::toAttachmentDto)
                .toList();
        response.setAttachments(attachmentDtos);

        List<HistoryDto> historyDtos = historyService.findTimeline(document.getId()).stream()
                .map(this::toHistoryDto)
                .toList();
        response.setHistory(historyDtos);
        return response;
    }

    private AttachmentDto toAttachmentDto(Attachment attachment) {
        AttachmentDto dto = new AttachmentDto();
        dto.setId(attachment.getId());
        dto.setFileName(attachment.getFileName());
        dto.setContentType(attachment.getContentType());
        dto.setFileSize(attachment.getFileSize());
        dto.setUploadedAt(attachment.getUploadedAt());
        return dto;
    }

    private HistoryDto toHistoryDto(DocumentHistory history) {
        HistoryDto dto = new HistoryDto();
        dto.setId(history.getId());
        dto.setAction(history.getAction());
        dto.setActor(history.getActor() != null ? history.getActor().getFullName() : null);
        dto.setTargetUser(history.getTargetUser() != null ? history.getTargetUser().getFullName() : null);
        dto.setRemark(history.getRemark());
        dto.setActionAt(history.getActionAt());
        return dto;
    }
}
