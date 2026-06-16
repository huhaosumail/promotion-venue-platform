CREATE TABLE IF NOT EXISTS activity (
    activity_id VARCHAR(32) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    biz_line VARCHAR(64) NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS stage_page (
    page_id VARCHAR(32) PRIMARY KEY,
    activity_id VARCHAR(32) NOT NULL,
    page_name VARCHAR(128) NOT NULL,
    stage_code VARCHAR(64) NOT NULL,
    stage_name VARCHAR(128) NOT NULL,
    stage_start_time DATETIME NOT NULL,
    stage_end_time DATETIME NOT NULL,
    published_version_id VARCHAR(32) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_page_activity (activity_id)
);

CREATE TABLE IF NOT EXISTS page_version (
    version_id VARCHAR(32) PRIMARY KEY,
    page_id VARCHAR(32) NOT NULL,
    version_no INT NOT NULL,
    status VARCHAR(32) NOT NULL,
    page_dsl_json JSON NOT NULL,
    operator VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_version_page (page_id),
    INDEX idx_version_page_status (page_id, status)
);

CREATE TABLE IF NOT EXISTS gray_rule (
    rule_id VARCHAR(32) PRIMARY KEY,
    page_id VARCHAR(32) NOT NULL,
    version_id VARCHAR(32) NOT NULL,
    traffic_percent INT NOT NULL,
    channels_json JSON NOT NULL,
    min_app_version VARCHAR(32) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_gray_page (page_id)
);

CREATE TABLE IF NOT EXISTS floor_template (
    template_code VARCHAR(64) PRIMARY KEY,
    template_name VARCHAR(128) NOT NULL,
    template_type VARCHAR(32) NOT NULL,
    component_type VARCHAR(64) NOT NULL,
    schema_version VARCHAR(32) NOT NULL,
    provider VARCHAR(64) NOT NULL,
    default_config_json JSON NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS publish_approval (
    approval_id VARCHAR(32) PRIMARY KEY,
    page_id VARCHAR(32) NOT NULL,
    target_version_id VARCHAR(32) NOT NULL,
    action_type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    submitter VARCHAR(64) NOT NULL,
    approver VARCHAR(64) NULL,
    comment_text VARCHAR(512) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_approval_page (page_id),
    INDEX idx_approval_status (status)
);

CREATE TABLE IF NOT EXISTS ab_metric_daily (
    metric_date DATE NOT NULL,
    page_id VARCHAR(32) NOT NULL,
    version_id VARCHAR(32) NOT NULL,
    event_type VARCHAR(32) NOT NULL,
    event_count BIGINT NOT NULL DEFAULT 0,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (metric_date, page_id, version_id, event_type)
);
