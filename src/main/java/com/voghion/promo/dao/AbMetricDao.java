package com.voghion.promo.dao;

import com.voghion.promo.model.AbEventType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AbMetricDao {

    private final JdbcTemplate jdbcTemplate;

    public AbMetricDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addEvent(LocalDate metricDate, String pageId, String versionId, AbEventType eventType, long delta) {
        jdbcTemplate.update("INSERT INTO ab_metric_daily(metric_date, page_id, version_id, event_type, event_count) VALUES(?,?,?,?,?) " +
                        "ON DUPLICATE KEY UPDATE event_count = event_count + VALUES(event_count)",
                metricDate, pageId, versionId, eventType.name(), delta);
    }

    public List<MetricAggregateRow> aggregate(String pageId, LocalDate startDate, LocalDate endDate) {
        return jdbcTemplate.query("SELECT version_id, event_type, SUM(event_count) AS total_count FROM ab_metric_daily " +
                        "WHERE page_id = ? AND metric_date BETWEEN ? AND ? GROUP BY version_id, event_type",
                (rs, rowNum) -> {
                    MetricAggregateRow row = new MetricAggregateRow();
                    row.setVersionId(rs.getString("version_id"));
                    row.setEventType(AbEventType.valueOf(rs.getString("event_type")));
                    row.setTotalCount(rs.getLong("total_count"));
                    return row;
                }, pageId, startDate, endDate);
    }

    public static class MetricAggregateRow {
        private String versionId;
        private AbEventType eventType;
        private long totalCount;

        public String getVersionId() { return versionId; }
        public void setVersionId(String versionId) { this.versionId = versionId; }
        public AbEventType getEventType() { return eventType; }
        public void setEventType(AbEventType eventType) { this.eventType = eventType; }
        public long getTotalCount() { return totalCount; }
        public void setTotalCount(long totalCount) { this.totalCount = totalCount; }
    }
}
