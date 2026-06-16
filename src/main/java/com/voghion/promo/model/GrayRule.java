package com.voghion.promo.model;

import java.util.Set;

public class GrayRule {
    private String ruleId;
    private String versionId;
    private int trafficPercent;
    private Set<String> channels;
    private String minAppVersion;
    private boolean enabled;

    public String getRuleId() { return ruleId; }
    public void setRuleId(String ruleId) { this.ruleId = ruleId; }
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
