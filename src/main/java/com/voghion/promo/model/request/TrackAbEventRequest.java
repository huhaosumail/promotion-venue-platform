package com.voghion.promo.model.request;

import com.voghion.promo.model.AbEventType;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class TrackAbEventRequest {
    @NotBlank
    private String userId;
    @NotBlank
    private String versionId;
    @NotNull
    private AbEventType eventType;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getVersionId() { return versionId; }
    public void setVersionId(String versionId) { this.versionId = versionId; }
    public AbEventType getEventType() { return eventType; }
    public void setEventType(AbEventType eventType) { this.eventType = eventType; }
}
