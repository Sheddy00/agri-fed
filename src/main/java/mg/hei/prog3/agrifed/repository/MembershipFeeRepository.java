package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.FeeFrequency;
import mg.hei.prog3.agrifed.model.FeeStatus;
import mg.hei.prog3.agrifed.model.MembershipFee;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class MembershipFeeRepository extends AbstractJdbcRepository<MembershipFee> {

    public MembershipFeeRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, "membership_fees");
    }

    public List<MembershipFee> findByCollectivityId(String collectivityId) {
        return query("SELECT * FROM membership_fees WHERE collectivity_id = ?", collectivityId);
    }

    public List<MembershipFee> findByCollectivityIdAndStatus(String collectivityId, FeeStatus status) {
        return query("SELECT * FROM membership_fees WHERE collectivity_id = ? AND status = ?",
                collectivityId, JdbcSupport.name(status));
    }

    @Override
    protected RowMapper<MembershipFee> rowMapper() {
        return (rs, rowNum) -> {
            MembershipFee fee = new MembershipFee();
            fee.setId(rs.getString("id"));
            fee.setCollectivityId(rs.getString("collectivity_id"));
            fee.setLabel(rs.getString("label"));
            fee.setStatus(JdbcSupport.enumValue(rs, "status", FeeStatus.class));
            fee.setFrequency(JdbcSupport.enumValue(rs, "frequency", FeeFrequency.class));
            fee.setEligibleSince(JdbcSupport.localDate(rs, "eligible_since"));
            fee.setAmount(rs.getBigDecimal("amount"));
            return fee;
        };
    }

    @Override
    protected Map<String, Object> columns(MembershipFee entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", entity.getId());
        values.put("collectivity_id", entity.getCollectivityId());
        values.put("label", entity.getLabel());
        values.put("status", JdbcSupport.name(entity.getStatus()));
        values.put("frequency", JdbcSupport.name(entity.getFrequency()));
        values.put("eligible_since", JdbcSupport.sqlDate(entity.getEligibleSince()));
        values.put("amount", entity.getAmount());
        return values;
    }

    @Override
    protected String getId(MembershipFee entity) {
        return entity.getId();
    }
}
