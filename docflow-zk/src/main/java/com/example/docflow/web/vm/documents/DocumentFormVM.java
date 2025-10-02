package com.example.docflow.web.vm.documents;

import com.example.docflow.web.client.ApiClient;
import com.example.docflow.web.client.dto.DocumentDetailDto;
import com.example.docflow.web.client.dto.DocumentRequestDto;
import com.example.docflow.web.client.dto.UserDto;
import com.example.docflow.web.client.security.SessionHelper;
import org.zkoss.bind.annotation.BindingParam;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.DependsOn;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventQueues;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.util.media.Media;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DocumentFormVM {

    private final List<String> types = List.of("OUTGOING", "INCOMING");
    private FormModel form;
    private List<UserDto> assignees = new ArrayList<>();
    private UserDto selectedAssignee;
    private List<UploadItem> attachments = new ArrayList<>();

    @Init
    public void init() {
        resetForm();
        loadAssignees();
    }

    public List<String> getTypes() {
        return types;
    }

    public FormModel getForm() {
        return form;
    }

    public List<UserDto> getAssignees() {
        return assignees;
    }

    public UserDto getSelectedAssignee() {
        return selectedAssignee;
    }

    public void setSelectedAssignee(UserDto selectedAssignee) {
        this.selectedAssignee = selectedAssignee;
    }

    public List<UploadItem> getAttachments() {
        return attachments;
    }

    @DependsOn("form.type")
    public boolean isShowSender() {
        return "INCOMING".equalsIgnoreCase(form.getType());
    }

    @DependsOn("form.type")
    public boolean isShowRecipient() {
        return "OUTGOING".equalsIgnoreCase(form.getType());
    }

    @Command
    @NotifyChange({"attachments"})
    public void upload(@BindingParam("media") Media media) {
        if (media == null) {
            return;
        }
        attachments.add(new UploadItem(media));
    }

    @Command
    @NotifyChange({"attachments"})
    public void clearUploads() {
        attachments.clear();
    }

    @Command
    @NotifyChange({"form", "selectedAssignee", "attachments"})
    public void reset() {
        resetForm();
        attachments.clear();
        selectedAssignee = null;
    }

    @Command
    public void submit() {
        String auth = SessionHelper.getAuthHeader();
        if (auth == null) {
            Executions.sendRedirect("/index.zul");
            return;
        }
        ApiClient client = new ApiClient();
        client.setAuthHeader(auth);
        DocumentRequestDto request = toRequest();
        List<Media> files = attachments.stream().map(UploadItem::getMedia).toList();
        DocumentDetailDto created = client.createDocument(request, files);
        Clients.showNotification("Đã tạo văn bản " + created.getReferenceNumber(), "info", null, null, 3000);
        EventQueues.lookup("docflow-documents", EventQueues.DESKTOP, true).publish(new Event("docflow-document-created", null, created));
        reset();
    }

    public String formatSize(long size) {
        if (size < 1024) {
            return size + " B";
        }
        double kb = size / 1024.0;
        if (kb < 1024) {
            return String.format("%.1f KB", kb);
        }
        return String.format("%.1f MB", kb / 1024.0);
    }

    private void loadAssignees() {
        String auth = SessionHelper.getAuthHeader();
        if (auth == null) {
            return;
        }
        ApiClient client = new ApiClient();
        client.setAuthHeader(auth);
        assignees = client.listUsers();
    }

    private void resetForm() {
        this.form = new FormModel();
        form.setType("OUTGOING");
    }

    private DocumentRequestDto toRequest() {
        DocumentRequestDto dto = new DocumentRequestDto();
        dto.setTitle(form.getTitle());
        dto.setReferenceNumber(form.getReferenceNumber());
        dto.setType(form.getType());
        dto.setContent(form.getContent());
        dto.setIssuedDate(form.getIssuedDate());
        dto.setReceivedDate(form.getReceivedDate());
        dto.setSender(form.getSender());
        dto.setRecipient(form.getRecipient());
        dto.setKeywords(form.getKeywords());
        dto.setAssigneeId(selectedAssignee != null ? selectedAssignee.getId() : null);
        return dto;
    }

    public static class FormModel {
        private String title;
        private String referenceNumber;
        private String type;
        private String keywords;
        private LocalDate issuedDate;
        private LocalDate receivedDate;
        private String sender;
        private String recipient;
        private String content;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getReferenceNumber() {
            return referenceNumber;
        }

        public void setReferenceNumber(String referenceNumber) {
            this.referenceNumber = referenceNumber;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getKeywords() {
            return keywords;
        }

        public void setKeywords(String keywords) {
            this.keywords = keywords;
        }

        public LocalDate getIssuedDate() {
            return issuedDate;
        }

        public void setIssuedDate(LocalDate issuedDate) {
            this.issuedDate = issuedDate;
        }

        public LocalDate getReceivedDate() {
            return receivedDate;
        }

        public void setReceivedDate(LocalDate receivedDate) {
            this.receivedDate = receivedDate;
        }

        public String getSender() {
            return sender;
        }

        public void setSender(String sender) {
            this.sender = sender;
        }

        public String getRecipient() {
            return recipient;
        }

        public void setRecipient(String recipient) {
            this.recipient = recipient;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    public static class UploadItem {
        private final Media media;

        public UploadItem(Media media) {
            this.media = media;
        }

        public Media getMedia() {
            return media;
        }

        public String getFileName() {
            return media.getName();
        }

        public long getSize() {
            return media.isBinary() ? media.getByteData().length : media.getStringData().length();
        }
    }
}
