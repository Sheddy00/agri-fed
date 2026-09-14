package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.Membership;
import mg.hei.prog3.agrifed.model.MembershipStatus;
import mg.hei.prog3.agrifed.model.Position;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class MembershipRepository extends AbstractJdbcRepository<Membership> {

    public MembershipRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, "memberships");
    }

    public List<Membership> findByCollectivityId(String collectivityId) {
        return query("SELECT * FROM memberships WHERE collectivity_id = ?", collectivityId);
    }

    public List<Membership> findByCollectivityIdAndStatus(String collectivityId, MembershipStatus status) {
        return query("SELECT * FROM memberships WHERE collectivity_id = ? AND status = ?",
                collectivityId, JdbcSupport.name(status));
    }

    public List<Membership> findByMemberId(String memberId) {
        return query("SELECT * FROM memberships WHERE member_id = ?", memberId);
    }

    public Optional<Membership> findByMemberIdAndCollectivityId(String memberId, String collectivityId) {
        return queryOne("SELECT * FROM memberships WHERE member_id = ? AND collectivity_id = ?",
                memberId, collectivityId);
    }

    public boolean existsByMemberIdAndCollectivityId(String memberId, String collectivityId) {
        return queryExists("member_id = ? AND collectivity_id = ?", memberId, collectivityId);
    }

    public boolean existsByCollectivityIdAndPositionAndStatus(String collectivityId, Position position,
                                                              MembershipStatus status) {
        return queryExists("collectivity_id = ? AND position = ? AND status = ?",
                collectivityId, JdbcSupport.name(position), JdbcSupport.name(status));
    }

    public long countByCollectivityIdAndStatusAndJoinDateBetween(String collectivityId, MembershipStatus status,
                                                                  LocalDate from, LocalDate to) {
        return queryCount("collectivity_id = ? AND status = ? AND join_date BETWEEN ? AND ?",
                collectivityId, JdbcSupport.name(status), JdbcSupport.sqlDate(from), JdbcSupport.sqlDate(to));
    }

    public long countByCollectivityIdAndJoinDateBetween(String collectivityId, LocalDate from, LocalDate to) {
        return queryCount("collectivity_id = ? AND join_date BETWEEN ? AND ?",
                collectivityId, JdbcSupport.sqlDate(from), JdbcSupport.sqlDate(to));
    }

    @Override
    protected RowMapper<Membership> rowMapper() {
        return (rs, rowNum) -> {
            Membership membership = new Membership();
            membership.setId(rs.getString("id"));
            membership.setMemberId(rs.getString("member_id"));
            membership.setCollectivityId(rs.getString("collectivity_id"));
            membership.setPosition(JdbcSupport.enumValue(rs, "position", Position.class));
            membership.setJoinDate(JdbcSupport.localDate(rs, "join_date"));
            membership.setStatus(JdbcSupport.enumValue(rs, "status", MembershipStatus.class));
            membership.setResignationDate(JdbcSupport.localDate(rs, "resignation_date"));
            return membership;
        };
    }

    @Override
    protected Map<String, Object> columns(Membership entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", entity.getId());
        values.put("member_id", entity.getMemberId());
        values.put("collectivity_id", entity.getCollectivityId());
        values.put("position", JdbcSupport.name(entity.getPosition()));
        values.put("join_date", JdbcSupport.sqlDate(entity.getJoinDate()));
        values.put("status", JdbcSupport.name(entity.getStatus()));
        values.put("resignation_date", JdbcSupport.sqlDate(entity.getResignationDate()));
        return values;
    }

    @Override
    protected String getId(Membership entity) {
        return entity.getId();
    }
}
