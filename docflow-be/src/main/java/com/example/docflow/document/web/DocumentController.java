package com.example.docflow.document.web;

import com.example.docflow.document.model.DocumentStatus;
import com.example.docflow.document.model.DocumentType;
import com.example.docflow.document.service.DocumentService;
import com.example.docflow.document.web.dto.DocumentActionRequest;
import com.example.docflow.document.web.dto.DocumentDetailResponse;
import com.example.docflow.document.web.dto.DocumentRequest;
import com.example.docflow.document.web.dto.DocumentResponse;
import com.example.docflow.security.CurrentUser;
import com.example.docflow.user.model.User;
import com.example.docflow.workflow.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final WorkflowService workflowService;
    private final CurrentUser currentUser;

    public DocumentController(DocumentService documentService,
                              WorkflowService workflowService,
                              CurrentUser currentUser) {
        this.documentService = documentService;
        this.workflowService = workflowService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public Page<DocumentResponse> search(@RequestParam(required = false) DocumentType type,
                                         @RequestParam(required = false) DocumentStatus status,
                                         @RequestParam(required = false) Long assigneeId,
                                         @RequestParam(required = false) String keyword,
                                         @PageableDefault(size = 20) Pageable pageable) {
        return documentService.search(type, status, assigneeId, keyword, pageable);
    }

    @GetMapping("/{id}")
    public DocumentDetailResponse detail(@PathVariable Long id) {
        return documentService.getDetail(id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentDetailResponse create(@RequestPart("document") @Valid DocumentRequest request,
                                         @RequestPart(value = "attachments", required = false) MultipartFile[] attachments) {
        User actor = currentUser.user();
        List<MultipartFile> files = attachments == null ? Collections.emptyList() : Arrays.asList(attachments);
        return documentService.create(request, actor, files);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentDetailResponse update(@PathVariable Long id,
                                         @RequestPart("document") @Valid DocumentRequest request,
                                         @RequestPart(value = "attachments", required = false) MultipartFile[] attachments) {
        User actor = currentUser.user();
        List<MultipartFile> files = attachments == null ? Collections.emptyList() : Arrays.asList(attachments);
        return documentService.update(id, request, actor, files);
    }

    @PostMapping("/{id}/approve")
    public DocumentDetailResponse approve(@PathVariable Long id, @RequestBody @Valid DocumentActionRequest request) {
        User actor = currentUser.user();
        return documentService.getDetail(workflowService.approve(id, actor, request.getRemark()).getId());
    }

    @PostMapping("/{id}/reject")
    public DocumentDetailResponse reject(@PathVariable Long id, @RequestBody @Valid DocumentActionRequest request) {
        User actor = currentUser.user();
        return documentService.getDetail(workflowService.reject(id, actor, request.getRemark()).getId());
    }

    @PostMapping("/{id}/forward")
    public DocumentDetailResponse forward(@PathVariable Long id, @RequestBody @Valid DocumentActionRequest request) {
        User actor = currentUser.user();
        return documentService.getDetail(workflowService.forward(id, actor, request.getTargetUserId(), request.getRemark()).getId());
    }
}
