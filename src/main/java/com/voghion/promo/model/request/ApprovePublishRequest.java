package com.voghion.promo.model.request;

import javax.validation.constraints.NotBlank;

public class ApprovePublishRequest {
    @NotBlank
    private String approver;
    private boolean approved;
    private String comment;

    public String getApprover() { return approver; }
    public void setApprover(String approver) { this.approver = approver; }
    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
