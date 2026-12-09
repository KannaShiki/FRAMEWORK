package app.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Acces PostgreSQL minimal. Parametres lus dans web.xml :
 * db-url, db-user, db-password.
 * Les dates/heures circulent en String : SQL fait le cast (?::date, ?::time).
 */
public class Db {

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "Driver PostgreSQL absent : mettre postgresql-*.jar dans lib/", e);
        }
    }

    private Db() {
    }

    public static Connection connection() throws SQLException {

        return DriverManager.getConnection(
                AppConfig.getRequired("db-url"),
                AppConfig.getRequired("db-user"),
                AppConfig.get("db-password", ""));
    }

    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... args) {

        try (Connection c = connection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            bind(ps, args);

            try (ResultSet rs = ps.executeQuery()) {

                List<T> liste = new ArrayList<>();

                while (rs.next()) {
                    liste.add(mapper.map(rs));
                }

                return liste;
            }

        } catch (SQLException e) {
            throw wrap(e);
        }
    }

    /** Premiere ligne ou null. */
    public static <T> T queryOne(String sql, RowMapper<T> mapper, Object... args) {

        List<T> liste = query(sql, mapper, args);

        return liste.isEmpty() ? null : liste.get(0);
    }

    public static int count(String sql, Object... args) {

        Integer n = queryOne(sql, rs -> rs.getInt(1), args);

        return n == null ? 0 : n;
    }

    public static int update(String sql, Object... args) {

        try (Connection c = connection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            bind(ps, args);

            return ps.executeUpdate();

        } catch (SQLException e) {
            throw wrap(e);
        }
    }

    private static void bind(PreparedStatement ps, Object[] args) throws SQLException {

        for (int i = 0; i < args.length; i++) {

            if (args[i] == null) {
                ps.setNull(i + 1, Types.NULL);
            } else {
                ps.setObject(i + 1, args[i]);
            }
        }
    }

    private static RuntimeException wrap(SQLException e) {

        if ("23505".equals(e.getSQLState())) {
            return new MetierException("Cette valeur existe deja (doublon).");
        }

        if ("23503".equals(e.getSQLState())) {
            return new MetierException(
                    "Operation impossible : l'element est lie a d'autres donnees.");
        }

        return new RuntimeException("Erreur SQL : " + e.getMessage(), e);
    }
}
