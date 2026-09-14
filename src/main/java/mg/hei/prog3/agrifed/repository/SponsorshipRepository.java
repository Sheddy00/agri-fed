package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.Sponsorship;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class SponsorshipRepository extends AbstractJdbcRepository<Sponsorship> {

    public SponsorshipRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, "sponsorships");
    }

    public List<Sponsorship> findBySponsoredId(String memberId) {
        return query("SELECT * FROM sponsorships WHERE sponsored_id = ?", memberId);
    }

    @Override
    protected RowMapper<Sponsorship> rowMapper() {
        return (rs, rowNum) -> {
            Sponsorship sponsorship = new Sponsorship();
            sponsorship.setId(rs.getString("id"));
            sponsorship.setSponsoredId(rs.getString("sponsored_id"));
            sponsorship.setSponsorId(rs.getString("sponsor_id"));
            sponsorship.setTargetCollectivityId(rs.getString("target_collectivity_id"));
            sponsorship.setRelationship(rs.getString("relationship"));
            return sponsorship;
        };
    }

    @Override
    protected Map<String, Object> columns(Sponsorship entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", entity.getId());
        values.put("sponsored_id", entity.getSponsoredId());
        values.put("sponsor_id", entity.getSponsorId());
        values.put("target_collectivity_id", entity.getTargetCollectivityId());
        values.put("relationship", entity.getRelationship());
        return values;
    }

    @Override
    protected String getId(Sponsorship entity) {
        return entity.getId();
    }
}
