package com.voghion.promo.dao;

import com.voghion.promo.model.Activity;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ActivityDao {

    private final JdbcTemplate jdbcTemplate;

    public ActivityDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(Activity activity) {
        jdbcTemplate.update("INSERT INTO activity(activity_id, name, biz_line, start_time, end_time) VALUES(?,?,?,?,?)",
                activity.getActivityId(), activity.getName(), activity.getBizLine(),
                Timestamp.valueOf(activity.getStartTime()), Timestamp.valueOf(activity.getEndTime()));
    }

    public Optional<Activity> findById(String activityId) {
        List<Activity> rows = jdbcTemplate.query(
                "SELECT activity_id, name, biz_line, start_time, end_time FROM activity WHERE activity_id = ?",
                (rs, rowNum) -> {
                    Activity a = new Activity();
                    a.setActivityId(rs.getString("activity_id"));
                    a.setName(rs.getString("name"));
                    a.setBizLine(rs.getString("biz_line"));
                    a.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
                    a.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
                    return a;
                }, activityId);
        return rows.isEmpty() ? Optional.<Activity>empty() : Optional.of(rows.get(0));
    }
}
