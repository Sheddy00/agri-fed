package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.Collectivity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class CollectivityRepository extends AbstractJdbcRepository<Collectivity> {

    public CollectivityRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, "collectivities");
    }

    public boolean existsByName(String name) {
        return queryExists("name = ?", name);
    }

    public boolean existsByNumber(Integer number) {
        return queryExists("number = ?", number);
    }

    public Optional<Collectivity> findByName(String name) {
        return queryOne("SELECT * FROM collectivities WHERE name = ?", name);
    }

    public Optional<Collectivity> findByNumber(Integer number) {
        return queryOne("SELECT * FROM collectivities WHERE number = ?", number);
    }

    @Override
    protected RowMapper<Collectivity> rowMapper() {
        return (rs, rowNum) -> {
            Collectivity collectivity = new Collectivity();
            collectivity.setId(rs.getString("id"));
            collectivity.setNumber((Integer) rs.getObject("number"));
            collectivity.setName(rs.getString("name"));
            collectivity.setCity(rs.getString("city"));
            collectivity.setSpecialty(rs.getString("specialty"));
            collectivity.setCreationDate(JdbcSupport.localDate(rs, "creation_date"));
            return collectivity;
        };
    }

    @Override
    protected Map<String, Object> columns(Collectivity entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", entity.getId());
        values.put("number", entity.getNumber());
        values.put("name", entity.getName());
        values.put("city", entity.getCity());
        values.put("specialty", entity.getSpecialty());
        values.put("creation_date", JdbcSupport.sqlDate(entity.getCreationDate()));
        return values;
    }

    @Override
    protected String getId(Collectivity entity) {
        return entity.getId();
    }
}
