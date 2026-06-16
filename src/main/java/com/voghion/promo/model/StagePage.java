package com.voghion.promo.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StagePage {
    private String pageId;
    private String activityId;
    private String pageName;
    private PageStage stage;
    private String publishedVersionId;
    private LocalDateTime updateTime;
    private List<GrayRule> grayRules = new ArrayList<GrayRule>();

    public String getPageId() { return pageId; }
    public void setPageId(String pageId) { this.pageId = pageId; }
    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public String getPageName() { return pageName; }
    public void setPageName(String pageName) { this.pageName = pageName; }
    public PageStage getStage() { return stage; }
    public void setStage(PageStage stage) { this.stage = stage; }
    public String getPublishedVersionId() { return publishedVersionId; }
    public void setPublishedVersionId(String publishedVersionId) { this.publishedVersionId = publishedVersionId; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    public List<GrayRule> getGrayRules() { return grayRules; }
    public void setGrayRules(List<GrayRule> grayRules) { this.grayRules = grayRules; }
}
