package com.example.docflow.web.vm.documents;

import com.example.docflow.web.client.ApiClient;
import com.example.docflow.web.client.dto.CurrentUserDto;
import com.example.docflow.web.client.dto.DocumentDetailDto;
import com.example.docflow.web.client.dto.HistoryDto;
import com.example.docflow.web.client.security.SessionHelper;
import org.zkoss.bind.BindUtils;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.ExecutionArgParam;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zk.ui.Executions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DocumentDetailVM {

    private Long documentId;
    private DocumentDetailDto document;
    private CurrentUserDto currentUser;
    private String attachmentBase;

    @Init
    public void init(@ExecutionArgParam("documentId") Long documentId) {
        this.documentId = documentId;
        this.currentUser = SessionHelper.getCurrentUser();
        if (this.currentUser == null) {
            Executions.sendRedirect("/index.zul");
            return;
        }
        this.attachmentBase = resolveAttachmentBase();
        reload();
    }

    public DocumentDetailDto getDocument() {
        return document;
    }

    public List<HistoryDto> getTimeline() {
        return document != null ? document.getHistory() : List.of();
    }

    public boolean isCanApprove() {
        if (document == null || currentUser == null) {
            return false;
        }
        if (!"LEADER".equalsIgnoreCase(currentUser.getRole())) {
            return false;
        }
        return "PENDING".equalsIgnoreCase(document.getStatus()) || "IN_PROGRESS".equalsIgnoreCase(document.getStatus());
    }

    public boolean isCanReject() {
        return isCanApprove();
    }

    public boolean isCanForward() {
        if (document == null) {
            return false;
        }
        return !"COMPLETED".equalsIgnoreCase(document.getStatus());
    }

    @Command
    public void approve() {
        openDialog("/WEB-INF/zul/documents/actions/approve-dialog.zul");
    }

    @Command
    public void reject() {
        openDialog("/WEB-INF/zul/documents/actions/reject-dialog.zul");
    }

    @Command
    public void forward() {
        openDialog("/WEB-INF/zul/documents/actions/forward-dialog.zul");
    }

    public void reload() {
        String auth = SessionHelper.getAuthHeader();
        if (auth == null) {
            Executions.sendRedirect("/index.zul");
            return;
        }
        ApiClient client = new ApiClient();
        client.setAuthHeader(auth);
        this.document = client.getDocumentDetail(documentId);
        BindUtils.postNotifyChange(null, null, this, "document");
        BindUtils.postNotifyChange(null, null, this, "timeline");
        BindUtils.postNotifyChange(null, null, this, "canApprove");
        BindUtils.postNotifyChange(null, null, this, "canReject");
        BindUtils.postNotifyChange(null, null, this, "canForward");
    }

    public String buildAttachmentUrl(Long attachmentId) {
        return attachmentBase + "/api/attachments/" + attachmentId;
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

    private void openDialog(String uri) {
        Map<String, Object> args = new HashMap<>();
        args.put("documentId", documentId);
        args.put("listener", (Runnable) this::reload);
        Executions.createComponents(uri, null, args);
    }

    private String resolveAttachmentBase() {
        String apiBase = Executions.getCurrent().getDesktop().getWebApp().getInitParameter("docflow.api.base");
        if (apiBase == null || apiBase.isBlank()) {
            apiBase = "http://localhost:8080";
        }
        return apiBase;
    }
}
