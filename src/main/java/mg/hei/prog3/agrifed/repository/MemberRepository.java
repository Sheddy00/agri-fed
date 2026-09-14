package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.Gender;
import mg.hei.prog3.agrifed.model.Member;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class MemberRepository extends AbstractJdbcRepository<Member> {

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, "members");
    }

    public boolean existsByEmail(String email) {
        return queryExists("email = ?", email);
    }

    public Optional<Member> findByEmail(String email) {
        return queryOne("SELECT * FROM members WHERE email = ?", email);
    }

    @Override
    protected RowMapper<Member> rowMapper() {
        return (rs, rowNum) -> {
            Member member = new Member();
            member.setId(rs.getString("id"));
            member.setLastName(rs.getString("last_name"));
            member.setFirstName(rs.getString("first_name"));
            member.setBirthDate(JdbcSupport.localDate(rs, "birth_date"));
            member.setGender(JdbcSupport.enumValue(rs, "gender", Gender.class));
            member.setAddress(rs.getString("address"));
            member.setJob(rs.getString("job"));
            member.setPhone(rs.getString("phone"));
            member.setEmail(rs.getString("email"));
            member.setFederationJoinDate(JdbcSupport.localDate(rs, "federation_join_date"));
            return member;
        };
    }

    @Override
    protected Map<String, Object> columns(Member entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", entity.getId());
        values.put("last_name", entity.getLastName());
        values.put("first_name", entity.getFirstName());
        values.put("birth_date", JdbcSupport.sqlDate(entity.getBirthDate()));
        values.put("gender", JdbcSupport.name(entity.getGender()));
        values.put("address", entity.getAddress());
        values.put("job", entity.getJob());
        values.put("phone", entity.getPhone());
        values.put("email", entity.getEmail());
        values.put("federation_join_date", JdbcSupport.sqlDate(entity.getFederationJoinDate()));
        return values;
    }

    @Override
    protected String getId(Member entity) {
        return entity.getId();
    }
}
