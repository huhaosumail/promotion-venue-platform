package com.voghion.promo.model;

import java.time.LocalDateTime;
import java.util.Map;

public class PageVersion {
    private String versionId;
    private String pageId;
    private int versionNo;
    private PageVersionStatus status;
    private Map<String, Object> pageDsl;
    private String operator;
    private LocalDateTime updateTime;

    public String getVersionId() { return versionId; }
    public void setVersionId(String versionId) { this.versionId = versionId; }
    public String getPageId() { return pageId; }
    public void setPageId(String pageId) { this.pageId = pageId; }
    public int getVersionNo() { return versionNo; }
    public void setVersionNo(int versionNo) { this.versionNo = versionNo; }
    public PageVersionStatus getStatus() { return status; }
    public void setStatus(PageVersionStatus status) { this.status = status; }
    public Map<String, Object> getPageDsl() { return pageDsl; }
    public void setPageDsl(Map<String, Object> pageDsl) { this.pageDsl = pageDsl; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
