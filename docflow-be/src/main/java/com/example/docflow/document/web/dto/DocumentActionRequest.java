package com.example.docflow.document.web.dto;

import jakarta.validation.constraints.NotBlank;

public class DocumentActionRequest {

    @NotBlank
    private String remark;

    private Long targetUserId;

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }
}
