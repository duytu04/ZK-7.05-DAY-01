package com.example.docflow.web.component.timeline;

import java.util.Collections;
import java.util.List;

import com.example.docflow.web.client.dto.HistoryDto;
import org.zkoss.zk.ui.Component;
import org.zkoss.zul.Div;

public class WorkflowTimeline extends Div {

    private List<HistoryDto> model = Collections.emptyList();
    private WorkflowTimelineRenderer renderer = new WorkflowTimelineRenderer();

    public WorkflowTimeline() {
        setSclass("timeline-container");
    }

    public List<HistoryDto> getModel() {
        return model;
    }

    public void setModel(List<HistoryDto> model) {
        this.model = model != null ? model : Collections.emptyList();
        render();
    }

    public WorkflowTimelineRenderer getRenderer() {
        return renderer;
    }

    public void setRenderer(WorkflowTimelineRenderer renderer) {
        this.renderer = renderer != null ? renderer : new WorkflowTimelineRenderer();
        render();
    }

    private void render() {
        clearChildren();
        for (HistoryDto item : model) {
            renderer.render(item, this);
        }
    }

    private void clearChildren() {
        Component child = getFirstChild();
        while (child != null) {
            Component next = child.getNextSibling();
            child.detach();
            child = next;
        }
    }
}
