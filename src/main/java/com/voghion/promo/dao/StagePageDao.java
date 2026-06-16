package com.voghion.promo.dao;

import com.voghion.promo.model.PageStage;
import com.voghion.promo.model.StagePage;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class StagePageDao {

    private final JdbcTemplate jdbcTemplate;

    public StagePageDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(StagePage page) {
        jdbcTemplate.update("INSERT INTO stage_page(page_id, activity_id, page_name, stage_code, stage_name, stage_start_time, stage_end_time, published_version_id) VALUES(?,?,?,?,?,?,?,?)",
                page.getPageId(), page.getActivityId(), page.getPageName(), page.getStage().getStageCode(),
                page.getStage().getStageName(), Timestamp.valueOf(page.getStage().getStartTime()),
                Timestamp.valueOf(page.getStage().getEndTime()), page.getPublishedVersionId());
    }

    public Optional<StagePage> findById(String pageId) {
        List<StagePage> rows = jdbcTemplate.query("SELECT * FROM stage_page WHERE page_id = ?",
                (rs, rowNum) -> {
                    StagePage page = new StagePage();
                    page.setPageId(rs.getString("page_id"));
                    page.setActivityId(rs.getString("activity_id"));
                    page.setPageName(rs.getString("page_name"));
                    page.setPublishedVersionId(rs.getString("published_version_id"));
                    page.setUpdateTime(rs.getTimestamp("updated_at").toLocalDateTime());
                    PageStage stage = new PageStage();
                    stage.setStageCode(rs.getString("stage_code"));
                    stage.setStageName(rs.getString("stage_name"));
                    stage.setStartTime(rs.getTimestamp("stage_start_time").toLocalDateTime());
                    stage.setEndTime(rs.getTimestamp("stage_end_time").toLocalDateTime());
                    page.setStage(stage);
                    return page;
                }, pageId);
        return rows.isEmpty() ? Optional.<StagePage>empty() : Optional.of(rows.get(0));
    }

    public void updatePublishedVersion(String pageId, String versionId) {
        jdbcTemplate.update("UPDATE stage_page SET published_version_id = ? WHERE page_id = ?", versionId, pageId);
    }
}
