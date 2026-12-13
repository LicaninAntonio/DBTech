package de.htwberlin.dbtech.aufgaben.ue03.dao.jdbc;

import de.htwberlin.dbtech.aufgaben.ue03.dao.VertragDao;
import de.htwberlin.dbtech.aufgaben.ue03.model.Vertrag;

import java.sql.Connection;
import java.util.Optional;

public class JdbcVertragDao extends AbstractJdbcDao implements VertragDao {

    public JdbcVertragDao(Connection connection) {
        super(connection);
    }

    @Override
    public Optional<Vertrag> findById(int id) {
        return queryOne("SELECT ID, Produkt_FK, Kunde_FK, Versicherungsbeginn FROM Vertrag WHERE ID = ?",
                rs -> new Vertrag(rs.getInt("ID"), rs.getInt("Produkt_FK"), rs.getInt("Kunde_FK"),
                        rs.getDate("Versicherungsbeginn").toLocalDate()),
                id);
    }
}
