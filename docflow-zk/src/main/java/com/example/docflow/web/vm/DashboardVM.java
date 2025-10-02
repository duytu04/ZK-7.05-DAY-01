package com.example.docflow.web.vm;

import com.example.docflow.web.client.ApiClient;
import com.example.docflow.web.client.security.SessionHelper;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zk.ui.Executions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardVM {

    private List<Map.Entry<String, Long>> statusEntries = new ArrayList<>();
    private List<Map.Entry<String, Long>> typeEntries = new ArrayList<>();

    @Init
    public void init() {
        refreshData();
    }

    public List<Map.Entry<String, Long>> getStatusEntries() {
        return statusEntries;
    }

    public List<Map.Entry<String, Long>> getTypeEntries() {
        return typeEntries;
    }

    @Command
    @NotifyChange({"statusEntries", "typeEntries"})
    public void refresh() {
        refreshData();
    }

    private void refreshData() {
        String auth = SessionHelper.getAuthHeader();
        if (auth == null) {
            Executions.sendRedirect("/index.zul");
            return;
        }
        ApiClient client = new ApiClient();
        client.setAuthHeader(auth);
        Map<String, Map<String, Long>> summary = client.dashboardSummary();
        this.statusEntries = summary.getOrDefault("statuses", Map.of()).entrySet().stream().toList();
        this.typeEntries = summary.getOrDefault("types", Map.of()).entrySet().stream().toList();
    }
}
