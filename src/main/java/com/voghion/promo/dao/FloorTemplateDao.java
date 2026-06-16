package com.voghion.promo.dao;

import com.voghion.promo.model.FloorComponentType;
import com.voghion.promo.model.FloorTemplate;
import com.voghion.promo.model.FloorTemplateType;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class FloorTemplateDao {

    private final JdbcTemplate jdbcTemplate;
    private final JsonCodec jsonCodec;

    public FloorTemplateDao(JdbcTemplate jdbcTemplate, JsonCodec jsonCodec) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonCodec = jsonCodec;
    }

    public long count() {
        Long c = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM floor_template", Long.class);
        return c == null ? 0L : c;
    }

    public void insert(FloorTemplate template) {
        jdbcTemplate.update("INSERT INTO floor_template(template_code, template_name, template_type, component_type, schema_version, provider, default_config_json) VALUES(?,?,?,?,?,?,CAST(? AS JSON))",
                template.getTemplateCode(), template.getTemplateName(), template.getTemplateType().name(),
                template.getComponentType().name(), template.getSchemaVersion(), template.getProvider(),
                jsonCodec.toJson(template.getDefaultConfig()));
    }

    public List<FloorTemplate> listAll() {
        return jdbcTemplate.query("SELECT * FROM floor_template ORDER BY template_code",
                (rs, rowNum) -> {
                    FloorTemplate tpl = new FloorTemplate();
                    tpl.setTemplateCode(rs.getString("template_code"));
                    tpl.setTemplateName(rs.getString("template_name"));
                    tpl.setTemplateType(FloorTemplateType.valueOf(rs.getString("template_type")));
                    tpl.setComponentType(FloorComponentType.valueOf(rs.getString("component_type")));
                    tpl.setSchemaVersion(rs.getString("schema_version"));
                    tpl.setProvider(rs.getString("provider"));
                    tpl.setDefaultConfig(jsonCodec.toMap(rs.getString("default_config_json")));
                    return tpl;
                });
    }
}
