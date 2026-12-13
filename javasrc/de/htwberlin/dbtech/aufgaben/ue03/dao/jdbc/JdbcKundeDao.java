package de.htwberlin.dbtech.aufgaben.ue03.dao.jdbc;

import de.htwberlin.dbtech.aufgaben.ue03.dao.KundeDao;
import de.htwberlin.dbtech.aufgaben.ue03.model.Kunde;

import java.sql.Connection;
import java.util.Optional;

public class JdbcKundeDao extends AbstractJdbcDao implements KundeDao {

    public JdbcKundeDao(Connection connection) {
        super(connection);
    }

    @Override
    public Optional<Kunde> findById(int id) {
        return queryOne("SELECT ID, Geburtsdatum FROM Kunde WHERE ID = ?",
                rs -> {
                    java.sql.Date datum = rs.getDate("Geburtsdatum");
                    return new Kunde(rs.getInt("ID"), datum == null ? null : datum.toLocalDate());
                },
                id);
    }
}
