package com.voghion.promo.model;

public class AbVersionReportRow {
    private String versionId;
    private long impression;
    private long click;
    private long conversion;
    private double ctr;
    private double conversionRate;

    public String getVersionId() { return versionId; }
    public void setVersionId(String versionId) { this.versionId = versionId; }
    public long getImpression() { return impression; }
    public void setImpression(long impression) { this.impression = impression; }
    public long getClick() { return click; }
    public void setClick(long click) { this.click = click; }
    public long getConversion() { return conversion; }
    public void setConversion(long conversion) { this.conversion = conversion; }
    public double getCtr() { return ctr; }
    public void setCtr(double ctr) { this.ctr = ctr; }
    public double getConversionRate() { return conversionRate; }
    public void setConversionRate(double conversionRate) { this.conversionRate = conversionRate; }
}
