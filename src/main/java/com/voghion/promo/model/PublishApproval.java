package com.voghion.promo.model;

import java.time.LocalDateTime;

public class PublishApproval {
    private String approvalId;
    private String pageId;
    private String targetVersionId;
    private PublishActionType actionType;
    private PublishApprovalStatus status;
    private String submitter;
    private String approver;
    private String comment;
    private LocalDateTime updateTime;

    public String getApprovalId() { return approvalId; }
    public void setApprovalId(String approvalId) { this.approvalId = approvalId; }
    public String getPageId() { return pageId; }
    public void setPageId(String pageId) { this.pageId = pageId; }
    public String getTargetVersionId() { return targetVersionId; }
    public void setTargetVersionId(String targetVersionId) { this.targetVersionId = targetVersionId; }
    public PublishActionType getActionType() { return actionType; }
    public void setActionType(PublishActionType actionType) { this.actionType = actionType; }
    public PublishApprovalStatus getStatus() { return status; }
    public void setStatus(PublishApprovalStatus status) { this.status = status; }
    public String getSubmitter() { return submitter; }
    public void setSubmitter(String submitter) { this.submitter = submitter; }
    public String getApprover() { return approver; }
    public void setApprover(String approver) { this.approver = approver; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
