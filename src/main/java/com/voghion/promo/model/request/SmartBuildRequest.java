package com.voghion.promo.model.request;

import java.io.Serializable;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

public class SmartBuildRequest implements Serializable {
    @NotBlank
    private String operator;
    @NotBlank
    private String prompt;
    private String category;
    private String theme;
    private String festival;
    private String audience;
    @DecimalMin("0")
    @DecimalMax("1")
    private Double targetConversionRate;
    private boolean saveAsDraft = true;

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public String getFestival() { return festival; }
    public void setFestival(String festival) { this.festival = festival; }
    public String getAudience() { return audience; }
    public void setAudience(String audience) { this.audience = audience; }
    public Double getTargetConversionRate() { return targetConversionRate; }
    public void setTargetConversionRate(Double targetConversionRate) { this.targetConversionRate = targetConversionRate; }
    public boolean isSaveAsDraft() { return saveAsDraft; }
    public void setSaveAsDraft(boolean saveAsDraft) { this.saveAsDraft = saveAsDraft; }
}
