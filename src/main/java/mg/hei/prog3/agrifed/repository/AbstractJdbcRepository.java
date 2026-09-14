package mg.hei.prog3.agrifed.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Base commune aux repositories en JDBC pur (org.springframework.jdbc, sans JPA/Hibernate) :
 * chaque sous-classe correspond a une table dont la cle primaire est la colonne texte "id",
 * fournit son RowMapper et la liste des colonnes a ecrire pour save().
 */
public abstract class AbstractJdbcRepository<T> {

    protected final JdbcTemplate jdbcTemplate;
    protected final NamedParameterJdbcTemplate namedJdbcTemplate;
    private final String table;

    protected AbstractJdbcRepository(JdbcTemplate jdbcTemplate, String table) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        this.table = table;
    }

    protected abstract RowMapper<T> rowMapper();

    /** Colonnes (nom -> valeur SQL-compatible) a ecrire, "id" inclus. */
    protected abstract Map<String, Object> columns(T entity);

    protected abstract String getId(T entity);

    public Optional<T> findById(String id) {
        return jdbcTemplate.query("SELECT * FROM " + table + " WHERE id = ?", rowMapper(), id)
                .stream().findFirst();
    }

    public List<T> findAll() {
        return jdbcTemplate.query("SELECT * FROM " + table, rowMapper());
    }

    public boolean existsById(String id) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    /** INSERT si l'id n'existe pas encore, UPDATE sinon (comportement equivalent a JpaRepository.save). */
    public T save(T entity) {
        Map<String, Object> values = columns(entity);
        if (existsById(getId(entity))) {
            String setClause = String.join(", ",
                    values.keySet().stream().filter(c -> !c.equals("id")).map(c -> c + " = :" + c).toList());
            namedJdbcTemplate.update(
                    "UPDATE " + table + " SET " + setClause + " WHERE id = :id",
                    new MapSqlParameterSource(values));
        } else {
            String columnList = String.join(", ", values.keySet());
            String paramList = String.join(", ", values.keySet().stream().map(c -> ":" + c).toList());
            namedJdbcTemplate.update(
                    "INSERT INTO " + table + " (" + columnList + ") VALUES (" + paramList + ")",
                    new MapSqlParameterSource(values));
        }
        return entity;
    }

    protected List<T> query(String sql, Object... args) {
        return jdbcTemplate.query(sql, rowMapper(), args);
    }

    protected Optional<T> queryOne(String sql, Object... args) {
        return query(sql, args).stream().findFirst();
    }

    protected boolean queryExists(String whereClause, Object... args) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE " + whereClause, Integer.class, args);
        return count != null && count > 0;
    }

    protected long queryCount(String whereClause, Object... args) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE " + whereClause, Long.class, args);
        return count == null ? 0L : count;
    }
}
