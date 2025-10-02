package com.example.docflow.dashboard.web;

import com.example.docflow.document.model.DocumentStatus;
import com.example.docflow.document.model.DocumentType;
import com.example.docflow.document.repo.DocumentRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DocumentRepository documentRepository;

    public DashboardController(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        Map<String, Object> payload = new HashMap<>();

        Map<DocumentType, Long> types = new EnumMap<>(DocumentType.class);
        for (DocumentType type : DocumentType.values()) {
            types.put(type, documentRepository.countByType(type));
        }

        Map<DocumentStatus, Long> statuses = new EnumMap<>(DocumentStatus.class);
        for (DocumentStatus status : DocumentStatus.values()) {
            statuses.put(status, documentRepository.countByStatus(status));
        }

        payload.put("types", types);
        payload.put("statuses", statuses);
        return payload;
    }
}
