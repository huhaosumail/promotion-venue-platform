package com.voghion.promo.model.request;

import java.util.Map;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class FloorTuneRequest {
    @NotBlank
    private String operator;
    @NotBlank
    private String sourceVersionId;
    @NotBlank
    private String floorId;
    private String floorType;
    private String floorTitle;
    @NotNull
    private Map<String, Object> configPatch;

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public String getSourceVersionId() { return sourceVersionId; }
    public void setSourceVersionId(String sourceVersionId) { this.sourceVersionId = sourceVersionId; }
    public String getFloorId() { return floorId; }
    public void setFloorId(String floorId) { this.floorId = floorId; }
    public String getFloorType() { return floorType; }
    public void setFloorType(String floorType) { this.floorType = floorType; }
    public String getFloorTitle() { return floorTitle; }
    public void setFloorTitle(String floorTitle) { this.floorTitle = floorTitle; }
    public Map<String, Object> getConfigPatch() { return configPatch; }
    public void setConfigPatch(Map<String, Object> configPatch) { this.configPatch = configPatch; }
}
