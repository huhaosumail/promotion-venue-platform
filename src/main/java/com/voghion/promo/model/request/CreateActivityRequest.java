package com.voghion.promo.model.request;

import javax.validation.constraints.NotBlank;

public class CreateActivityRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String bizLine;
    @NotBlank
    private String startTime;
    @NotBlank
    private String endTime;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBizLine() { return bizLine; }
    public void setBizLine(String bizLine) { this.bizLine = bizLine; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
}
