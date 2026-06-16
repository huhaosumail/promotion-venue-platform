package com.voghion.promo.dao;

import com.voghion.promo.model.PageVersion;
import com.voghion.promo.model.PageVersionStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PageVersionDao {

    private final JdbcTemplate jdbcTemplate;
    private final JsonCodec jsonCodec;

    public PageVersionDao(JdbcTemplate jdbcTemplate, JsonCodec jsonCodec) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonCodec = jsonCodec;
    }

    public void insert(PageVersion version) {
        jdbcTemplate.update("INSERT INTO page_version(version_id, page_id, version_no, status, page_dsl_json, operator) VALUES(?,?,?,?,CAST(? AS JSON),?)",
                version.getVersionId(), version.getPageId(), version.getVersionNo(), version.getStatus().name(),
                jsonCodec.toJson(version.getPageDsl()), version.getOperator());
    }

    public int nextVersionNo(String pageId) {
        Integer v = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(version_no), 0) + 1 FROM page_version WHERE page_id = ?",
                Integer.class, pageId);
        return v == null ? 1 : v;
    }

    public Optional<PageVersion> findById(String versionId) {
        List<PageVersion> rows = jdbcTemplate.query("SELECT * FROM page_version WHERE version_id = ?",
                (rs, rowNum) -> mapVersion(rs.getString("version_id"), rs.getString("page_id"),
                        rs.getInt("version_no"), rs.getString("status"), rs.getString("page_dsl_json"),
                        rs.getString("operator"), rs.getTimestamp("updated_at").toLocalDateTime()),
                versionId);
        return rows.isEmpty() ? Optional.<PageVersion>empty() : Optional.of(rows.get(0));
    }

    public Optional<PageVersion> findLatestDraft(String pageId) {
        List<PageVersion> rows = jdbcTemplate.query(
                "SELECT * FROM page_version WHERE page_id = ? AND status = ? ORDER BY version_no DESC LIMIT 1",
                (rs, rowNum) -> mapVersion(rs.getString("version_id"), rs.getString("page_id"),
                        rs.getInt("version_no"), rs.getString("status"), rs.getString("page_dsl_json"),
                        rs.getString("operator"), rs.getTimestamp("updated_at").toLocalDateTime()),
                pageId, PageVersionStatus.DRAFT.name());
        return rows.isEmpty() ? Optional.<PageVersion>empty() : Optional.of(rows.get(0));
    }

    public void updateStatus(String versionId, PageVersionStatus status, String operator) {
        jdbcTemplate.update("UPDATE page_version SET status = ?, operator = ? WHERE version_id = ?",
                status.name(), operator, versionId);
    }

    private PageVersion mapVersion(String versionId, String pageId, int versionNo, String status,
                                   String pageDslJson, String operator, java.time.LocalDateTime updateTime) {
        PageVersion v = new PageVersion();
        v.setVersionId(versionId);
        v.setPageId(pageId);
        v.setVersionNo(versionNo);
        v.setStatus(PageVersionStatus.valueOf(status));
        v.setPageDsl(jsonCodec.toMap(pageDslJson));
        v.setOperator(operator);
        v.setUpdateTime(updateTime);
        return v;
    }
}
