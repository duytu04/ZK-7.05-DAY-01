package com.example.docflow.web.vm.documents;

import com.example.docflow.web.client.ApiClient;
import com.example.docflow.web.client.dto.DocumentDto;
import com.example.docflow.web.client.dto.PageResult;
import com.example.docflow.web.client.dto.UserDto;
import com.example.docflow.web.client.security.SessionHelper;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.EventQueue;
import org.zkoss.zk.ui.event.EventQueues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DocumentListVM {

    private final List<String> types = List.of("OUTGOING", "INCOMING");
    private final List<String> statuses = List.of("PENDING", "IN_PROGRESS", "APPROVED", "REJECTED", "COMPLETED");

    private List<DocumentDto> documents = new ArrayList<>();
    private List<UserDto> assignees = new ArrayList<>();
    private DocumentDto selectedDocument;
    private UserDto selectedAssignee;
    private String selectedType;
    private String selectedStatus;
    private String keyword;

    private final int pageSize = 10;
    private long totalSize;
    private int activePage;

    @Init
    public void init() {
        loadAssignees();
        searchInternal(0);
        subscribeRefreshQueue();
    }

    public List<String> getTypes() {
        return types;
    }

    public List<String> getStatuses() {
        return statuses;
    }

    public List<DocumentDto> getDocuments() {
        return documents;
    }

    public DocumentDto getSelectedDocument() {
        return selectedDocument;
    }

    public void setSelectedDocument(DocumentDto selectedDocument) {
        this.selectedDocument = selectedDocument;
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

    public String getSelectedType() {
        return selectedType;
    }

    public void setSelectedType(String selectedType) {
        this.selectedType = selectedType;
    }

    public String getSelectedStatus() {
        return selectedStatus;
    }

    public void setSelectedStatus(String selectedStatus) {
        this.selectedStatus = selectedStatus;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalSize() {
        return totalSize;
    }

    public int getActivePage() {
        return activePage;
    }

    @Command
    @NotifyChange({"documents", "totalSize", "activePage"})
    public void search() {
        this.activePage = 0;
        searchInternal(0);
    }

    @Command
    @NotifyChange({"documents", "totalSize", "activePage", "selectedAssignee", "selectedStatus", "selectedType", "keyword"})
    public void clearFilters() {
        this.selectedAssignee = null;
        this.selectedStatus = null;
        this.selectedType = null;
        this.keyword = null;
        this.activePage = 0;
        searchInternal(0);
    }

    @Command
    @NotifyChange({"documents", "totalSize", "activePage"})
    public void goToPage(int page) {
        this.activePage = page;
        searchInternal(page);
    }

    @Command
    public void openDetail() {
        if (selectedDocument == null) {
            return;
        }
        Map<String, Object> params = Map.of("documentId", selectedDocument.getId());
        Executions.createComponents("/WEB-INF/zul/documents/document-detail.zul", null, params);
    }

    @Command
    public void openActions() {
        openDetail();
    }

    private void searchInternal(int page) {
        String auth = SessionHelper.getAuthHeader();
        if (auth == null) {
            Executions.sendRedirect("/index.zul");
            return;
        }
        ApiClient client = new ApiClient();
        client.setAuthHeader(auth);
        Map<String, String> params = new HashMap<>();
        params.put("page", String.valueOf(page));
        params.put("size", String.valueOf(pageSize));
        params.put("keyword", keyword);
        params.put("type", selectedType);
        params.put("status", selectedStatus);
        if (selectedAssignee != null) {
            params.put("assigneeId", String.valueOf(selectedAssignee.getId()));
        }
        PageResult<DocumentDto> pageResult = client.searchDocuments(params);
        this.documents = pageResult.getContent();
        this.totalSize = pageResult.getTotalElements();
    }

    private void loadAssignees() {
        String auth = SessionHelper.getAuthHeader();
        if (auth == null) {
            return;
        }
        ApiClient client = new ApiClient();
        client.setAuthHeader(auth);
        this.assignees = client.listUsers();
    }

    private void subscribeRefreshQueue() {
        EventQueue<Event> queue = EventQueues.lookup("docflow-documents", EventQueues.DESKTOP, true);
        queue.subscribe((EventListener<Event>) event -> {
            searchInternal(activePage);
            org.zkoss.bind.BindUtils.postNotifyChange(null, null, this, "documents");
            org.zkoss.bind.BindUtils.postNotifyChange(null, null, this, "totalSize");
        });
    }
}
