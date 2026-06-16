package com.voghion.promo.model.request;

import javax.validation.constraints.NotBlank;

public class CreateStagePageRequest {
    @NotBlank
    private String activityId;
    @NotBlank
    private String pageName;
    @NotBlank
    private String stageCode;
    @NotBlank
    private String stageName;
    @NotBlank
    private String startTime;
    @NotBlank
    private String endTime;

    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public String getPageName() { return pageName; }
    public void setPageName(String pageName) { this.pageName = pageName; }
    public String getStageCode() { return stageCode; }
    public void setStageCode(String stageCode) { this.stageCode = stageCode; }
    public String getStageName() { return stageName; }
    public void setStageName(String stageName) { this.stageName = stageName; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
}
