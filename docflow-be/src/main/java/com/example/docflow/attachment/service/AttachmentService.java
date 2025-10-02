package com.example.docflow.attachment.service;

import com.example.docflow.attachment.model.Attachment;
import com.example.docflow.attachment.repo.AttachmentRepository;
import com.example.docflow.document.model.Document;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final Path storageRoot;

    public AttachmentService(AttachmentRepository attachmentRepository,
                             @Value("${app.storage.attachments:uploads}") String storagePath) {
        this.attachmentRepository = attachmentRepository;
        this.storageRoot = Paths.get(storagePath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.storageRoot);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to initialize attachment storage", e);
        }
    }

    public Attachment store(Document document, MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalStateException("Cannot store empty file");
        }
        String extension = extractExtension(file.getOriginalFilename());
        String generatedName = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);
        Path destination = storageRoot.resolve(generatedName);
        try {
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store file", e);
        }

        Attachment attachment = new Attachment();
        attachment.setDocument(document);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setContentType(file.getContentType());
        attachment.setFileSize(file.getSize());
        attachment.setStoragePath(destination.toString());
        return attachmentRepository.save(attachment);
    }

    @Transactional(readOnly = true)
    public Attachment require(Long id) {
        return attachmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Attachment not found: " + id));
    }

    @Transactional(readOnly = true)
    public Resource load(Long id) {
        Attachment attachment = require(id);
        try {
            Path path = Paths.get(attachment.getStoragePath());
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists()) {
                throw new IllegalStateException("Attachment content missing: " + attachment.getFileName());
            }
            return resource;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load attachment", e);
        }
    }

    @Transactional(readOnly = true)
    public List<Attachment> findByDocument(Long documentId) {
        return attachmentRepository.findByDocumentId(documentId);
    }

    private String extractExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int idx = filename.lastIndexOf('.');
        if (idx < 0) {
            return "";
        }
        return filename.substring(idx + 1);
    }
}
