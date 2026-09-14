package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.Attendance;
import mg.hei.prog3.agrifed.model.AttendanceStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class AttendanceRepository extends AbstractJdbcRepository<Attendance> {

    public AttendanceRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, "attendances");
    }

    public List<Attendance> findByActivityId(String activityId) {
        return query("SELECT * FROM attendances WHERE activity_id = ?", activityId);
    }

    public boolean existsByActivityIdAndMemberId(String activityId, String memberId) {
        return queryExists("activity_id = ? AND member_id = ?", activityId, memberId);
    }

    /** Presences des activites d'une collectivite dont la date tombe dans [from, to]. */
    public List<Attendance> findByActivityCollectivityIdAndActivityDateBetween(String collectivityId,
                                                                               LocalDate from, LocalDate to) {
        return jdbcTemplate.query(
                "SELECT a.* FROM attendances a JOIN activities act ON act.id = a.activity_id "
                        + "WHERE act.collectivity_id = ? AND act.activity_date BETWEEN ? AND ?",
                rowMapper(), collectivityId, JdbcSupport.sqlDate(from), JdbcSupport.sqlDate(to));
    }

    @Override
    protected RowMapper<Attendance> rowMapper() {
        return (rs, rowNum) -> {
            Attendance attendance = new Attendance();
            attendance.setId(rs.getString("id"));
            attendance.setActivityId(rs.getString("activity_id"));
            attendance.setMemberId(rs.getString("member_id"));
            attendance.setStatus(JdbcSupport.enumValue(rs, "status", AttendanceStatus.class));
            attendance.setReason(rs.getString("reason"));
            attendance.setVisitor(rs.getBoolean("visitor"));
            attendance.setRecordedAt(JdbcSupport.instant(rs, "recorded_at"));
            return attendance;
        };
    }

    @Override
    protected Map<String, Object> columns(Attendance entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", entity.getId());
        values.put("activity_id", entity.getActivityId());
        values.put("member_id", entity.getMemberId());
        values.put("status", JdbcSupport.name(entity.getStatus()));
        values.put("reason", entity.getReason());
        values.put("visitor", entity.isVisitor());
        values.put("recorded_at", JdbcSupport.sqlTimestamp(entity.getRecordedAt()));
        return values;
    }

    @Override
    protected String getId(Attendance entity) {
        return entity.getId();
    }
}
