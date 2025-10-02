package com.example.docflow.web.component.timeline;

import java.time.format.DateTimeFormatter;

import com.example.docflow.web.client.dto.HistoryDto;
import org.zkoss.zul.Div;
import org.zkoss.zul.Label;

public class WorkflowTimelineRenderer {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void render(HistoryDto history, Div container) {
        Div entry = new Div();
        entry.setSclass("timeline-entry");

        Label headline = new Label(history.getAction() + " - " + safe(history.getActor()));
        headline.setStyle("font-weight:bold;");
        entry.appendChild(headline);

        if (history.getRemark() != null && !history.getRemark().isBlank()) {
            Label remark = new Label(history.getRemark());
            remark.setStyle("display:block;margin-top:4px;");
            entry.appendChild(remark);
        }

        if (history.getTargetUser() != null) {
            Label target = new Label("Chuyển tới: " + history.getTargetUser());
            target.setStyle("display:block;margin-top:4px;color:#1f5faa;");
            entry.appendChild(target);
        }

        if (history.getActionAt() != null) {
            Label timestamp = new Label(history.getActionAt().format(FORMATTER));
            timestamp.setSclass("timestamp");
            entry.appendChild(timestamp);
        }

        container.appendChild(entry);
    }

    private String safe(String value) {
        return value != null ? value : "Không xác định";
    }
}
