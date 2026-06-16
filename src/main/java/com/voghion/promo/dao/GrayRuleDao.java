package com.voghion.promo.dao;

import com.voghion.promo.model.GrayRule;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class GrayRuleDao {

    private final JdbcTemplate jdbcTemplate;
    private final JsonCodec jsonCodec;

    public GrayRuleDao(JdbcTemplate jdbcTemplate, JsonCodec jsonCodec) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonCodec = jsonCodec;
    }

    public void insert(String pageId, GrayRule rule) {
        jdbcTemplate.update("INSERT INTO gray_rule(rule_id, page_id, version_id, traffic_percent, channels_json, min_app_version, enabled) VALUES(?,?,?,?,CAST(? AS JSON),?,?)",
                rule.getRuleId(), pageId, rule.getVersionId(), rule.getTrafficPercent(), jsonCodec.toJson(rule.getChannels()),
                rule.getMinAppVersion(), rule.isEnabled());
    }

    public List<GrayRule> listByPageId(String pageId) {
        return jdbcTemplate.query("SELECT * FROM gray_rule WHERE page_id = ? ORDER BY updated_at DESC",
                (rs, rowNum) -> {
                    GrayRule rule = new GrayRule();
                    rule.setRuleId(rs.getString("rule_id"));
                    rule.setVersionId(rs.getString("version_id"));
                    rule.setTrafficPercent(rs.getInt("traffic_percent"));
                    rule.setChannels(jsonCodec.toStringSet(rs.getString("channels_json")));
                    rule.setMinAppVersion(rs.getString("min_app_version"));
                    rule.setEnabled(rs.getBoolean("enabled"));
                    return rule;
                }, pageId);
    }
}
