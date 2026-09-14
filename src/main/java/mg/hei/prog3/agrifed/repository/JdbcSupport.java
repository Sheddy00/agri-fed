package mg.hei.prog3.agrifed.repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;

/** Petites conversions repetees par les RowMapper et les save() des repositories JDBC. */
final class JdbcSupport {

    private JdbcSupport() {
    }

    static LocalDate localDate(ResultSet rs, String column) throws SQLException {
        Date date = rs.getDate(column);
        return date == null ? null : date.toLocalDate();
    }

    static Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    static <E extends Enum<E>> E enumValue(ResultSet rs, String column, Class<E> type) throws SQLException {
        String value = rs.getString(column);
        return value == null ? null : Enum.valueOf(type, value);
    }

    static Object sqlDate(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }

    static Object sqlTimestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }

    static String name(Enum<?> value) {
        return value == null ? null : value.name();
    }
}
