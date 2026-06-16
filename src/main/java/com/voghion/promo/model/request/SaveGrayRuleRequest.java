package com.voghion.promo.model.request;

import java.util.Set;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class SaveGrayRuleRequest {
    @NotBlank
    private String versionId;
    @Min(0)
    @Max(100)
    private int trafficPercent;
    @NotNull
    private Set<String> channels;
    @NotBlank
    private String minAppVersion;
    private boolean enabled = true;

    public String getVersionId() { return versionId; }
    public void setVersionId(String versionId) { this.versionId = versionId; }
    public int getTrafficPercent() { return trafficPercent; }
    public void setTrafficPercent(int trafficPercent) { this.trafficPercent = trafficPercent; }
    public Set<String> getChannels() { return channels; }
    public void setChannels(Set<String> channels) { this.channels = channels; }
    public String getMinAppVersion() { return minAppVersion; }
    public void setMinAppVersion(String minAppVersion) { this.minAppVersion = minAppVersion; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
