package com.voghion.promo.model.request;

import java.util.Map;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class SaveDraftRequest {
    @NotBlank
    private String operator;
    @NotNull
    private Map<String, Object> pageDsl;

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public Map<String, Object> getPageDsl() { return pageDsl; }
    public void setPageDsl(Map<String, Object> pageDsl) { this.pageDsl = pageDsl; }
}
