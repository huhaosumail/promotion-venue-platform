package com.voghion.promo.agent;

import java.io.Serializable;

public class NativeBuildIntent implements Serializable {
    private String prompt;
    private String category;
    private String theme;
    private String festival;
    private String audience;
    private double targetConversionRate;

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
    public double getTargetConversionRate() { return targetConversionRate; }
    public void setTargetConversionRate(double targetConversionRate) { this.targetConversionRate = targetConversionRate; }
}
