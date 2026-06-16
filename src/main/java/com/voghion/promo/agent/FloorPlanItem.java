package com.voghion.promo.agent;

import java.io.Serializable;
import java.util.Map;

public class FloorPlanItem implements Serializable {
    private String floorId;
    private String type;
    private Map<String, Object> config;

    public String getFloorId() { return floorId; }
    public void setFloorId(String floorId) { this.floorId = floorId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Map<String, Object> getConfig() { return config; }
    public void setConfig(Map<String, Object> config) { this.config = config; }
}
