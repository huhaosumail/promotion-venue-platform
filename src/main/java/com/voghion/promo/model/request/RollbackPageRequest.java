package com.voghion.promo.model.request;

import javax.validation.constraints.NotBlank;

public class RollbackPageRequest {
    @NotBlank
    private String operator;
    @NotBlank
    private String targetVersionId;
    private String comment;

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public String getTargetVersionId() { return targetVersionId; }
    public void setTargetVersionId(String targetVersionId) { this.targetVersionId = targetVersionId; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
