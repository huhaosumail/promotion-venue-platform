package com.voghion.promo.dao;

import com.voghion.promo.model.PublishActionType;
import com.voghion.promo.model.PublishApproval;
import com.voghion.promo.model.PublishApprovalStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PublishApprovalDao {

    private final JdbcTemplate jdbcTemplate;

    public PublishApprovalDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(PublishApproval approval) {
        jdbcTemplate.update("INSERT INTO publish_approval(approval_id, page_id, target_version_id, action_type, status, submitter, approver, comment_text) VALUES(?,?,?,?,?,?,?,?)",
                approval.getApprovalId(), approval.getPageId(), approval.getTargetVersionId(),
                approval.getActionType().name(), approval.getStatus().name(), approval.getSubmitter(),
                approval.getApprover(), approval.getComment());
    }

    public Optional<PublishApproval> findById(String approvalId) {
        List<PublishApproval> rows = jdbcTemplate.query("SELECT * FROM publish_approval WHERE approval_id = ?",
                (rs, rowNum) -> map(rs.getString("approval_id"), rs.getString("page_id"),
                        rs.getString("target_version_id"), rs.getString("action_type"),
                        rs.getString("status"), rs.getString("submitter"),
                        rs.getString("approver"), rs.getString("comment_text"),
                        rs.getTimestamp("updated_at").toLocalDateTime()),
                approvalId);
        return rows.isEmpty() ? Optional.<PublishApproval>empty() : Optional.of(rows.get(0));
    }

    public void updateStatus(String approvalId, PublishApprovalStatus status, String approver, String comment) {
        jdbcTemplate.update("UPDATE publish_approval SET status = ?, approver = ?, comment_text = ? WHERE approval_id = ?",
                status.name(), approver, comment, approvalId);
    }

    private PublishApproval map(String approvalId, String pageId, String targetVersionId, String actionType,
                                String status, String submitter, String approver, String comment,
                                java.time.LocalDateTime updateTime) {
        PublishApproval approval = new PublishApproval();
        approval.setApprovalId(approvalId);
        approval.setPageId(pageId);
        approval.setTargetVersionId(targetVersionId);
        approval.setActionType(PublishActionType.valueOf(actionType));
        approval.setStatus(PublishApprovalStatus.valueOf(status));
        approval.setSubmitter(submitter);
        approval.setApprover(approver);
        approval.setComment(comment);
        approval.setUpdateTime(updateTime);
        return approval;
    }
}
