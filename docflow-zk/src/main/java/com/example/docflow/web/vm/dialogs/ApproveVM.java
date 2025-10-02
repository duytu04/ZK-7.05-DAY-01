package com.example.docflow.web.vm.dialogs;

import com.example.docflow.web.client.ApiClient;
import com.example.docflow.web.client.dto.DocumentDetailDto;
import com.example.docflow.web.client.security.SessionHelper;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.ContextParam;
import org.zkoss.bind.annotation.ContextType;
import org.zkoss.bind.annotation.ExecutionArgParam;
import org.zkoss.bind.annotation.Init;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Window;

public class ApproveVM {

    private Long documentId;
    private Runnable listener;
    private String remark;

    @Init
    public void init(@ExecutionArgParam("documentId") Long documentId,
                     @ExecutionArgParam("listener") Runnable listener) {
        this.documentId = documentId;
        this.listener = listener;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Command
    public void submit(@ContextParam(ContextType.COMPONENT) Component component) {
        String auth = SessionHelper.getAuthHeader();
        if (auth == null) {
            Executions.sendRedirect("/index.zul");
            return;
        }
        ApiClient client = new ApiClient();
        client.setAuthHeader(auth);
        DocumentDetailDto dto = client.approve(documentId, remark);
        Clients.showNotification("Đã phê duyệt văn bản " + dto.getReferenceNumber(), "info", null, null, 3000);
        if (listener != null) {
            listener.run();
        }
        close(component);
    }

    @Command
    public void cancel(@ContextParam(ContextType.COMPONENT) Component component) {
        close(component);
    }

    private void close(Component component) {
        if (component instanceof Window window) {
            window.detach();
        }
    }
}
