package com.voghion.promo.model;

import java.util.List;
import java.util.Map;

public class SmartBuildResult {
    private String mode;
    private String summary;
    private List<String> workflowTrace;
    private Map<String, Object> generatedDsl;
    private PageVersion savedDraftVersion;

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<String> getWorkflowTrace() { return workflowTrace; }
    public void setWorkflowTrace(List<String> workflowTrace) { this.workflowTrace = workflowTrace; }
    public Map<String, Object> getGeneratedDsl() { return generatedDsl; }
    public void setGeneratedDsl(Map<String, Object> generatedDsl) { this.generatedDsl = generatedDsl; }
    public PageVersion getSavedDraftVersion() { return savedDraftVersion; }
    public void setSavedDraftVersion(PageVersion savedDraftVersion) { this.savedDraftVersion = savedDraftVersion; }
}
