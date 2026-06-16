package com.voghion.promo.model;

import java.util.Map;

public class FloorTemplate {
    private String templateCode;
    private String templateName;
    private FloorTemplateType templateType;
    private FloorComponentType componentType;
    private String schemaVersion;
    private String provider;
    private Map<String, Object> defaultConfig;

    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public FloorTemplateType getTemplateType() { return templateType; }
    public void setTemplateType(FloorTemplateType templateType) { this.templateType = templateType; }
    public FloorComponentType getComponentType() { return componentType; }
    public void setComponentType(FloorComponentType componentType) { this.componentType = componentType; }
    public String getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(String schemaVersion) { this.schemaVersion = schemaVersion; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public Map<String, Object> getDefaultConfig() { return defaultConfig; }
    public void setDefaultConfig(Map<String, Object> defaultConfig) { this.defaultConfig = defaultConfig; }
}
