package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.Activity;
import mg.hei.prog3.agrifed.model.ActivityType;
import mg.hei.prog3.agrifed.model.Position;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ActivityRepository extends AbstractJdbcRepository<Activity> {

    public ActivityRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, "activities");
    }

    public List<Activity> findByCollectivityId(String collectivityId) {
        return query("SELECT * FROM activities WHERE collectivity_id = ?", collectivityId);
    }

    public List<Activity> findByCollectivityIdAndDateBetween(String collectivityId, LocalDate from, LocalDate to) {
        return query("SELECT * FROM activities WHERE collectivity_id = ? AND activity_date BETWEEN ? AND ?",
                collectivityId, JdbcSupport.sqlDate(from), JdbcSupport.sqlDate(to));
    }

    @Override
    protected RowMapper<Activity> rowMapper() {
        return (rs, rowNum) -> {
            Activity activity = new Activity();
            activity.setId(rs.getString("id"));
            activity.setCollectivityId(rs.getString("collectivity_id"));
            activity.setLabel(rs.getString("label"));
            activity.setType(JdbcSupport.enumValue(rs, "type", ActivityType.class));
            activity.setDate(JdbcSupport.localDate(rs, "activity_date"));
            activity.setAttendanceMandatory(rs.getBoolean("attendance_mandatory"));
            activity.setTargetPosition(JdbcSupport.enumValue(rs, "target_position", Position.class));
            return activity;
        };
    }

    @Override
    protected Map<String, Object> columns(Activity entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", entity.getId());
        values.put("collectivity_id", entity.getCollectivityId());
        values.put("label", entity.getLabel());
        values.put("type", JdbcSupport.name(entity.getType()));
        values.put("activity_date", JdbcSupport.sqlDate(entity.getDate()));
        values.put("attendance_mandatory", entity.isAttendanceMandatory());
        values.put("target_position", JdbcSupport.name(entity.getTargetPosition()));
        return values;
    }

    @Override
    protected String getId(Activity entity) {
        return entity.getId();
    }
}
