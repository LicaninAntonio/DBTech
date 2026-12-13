package de.htwberlin.dbtech.aufgaben.ue03.dao.jdbc;

import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungsartDao;
import de.htwberlin.dbtech.aufgaben.ue03.model.Deckungsart;

import java.sql.Connection;
import java.util.Optional;

public class JdbcDeckungsartDao extends AbstractJdbcDao implements DeckungsartDao {

    public JdbcDeckungsartDao(Connection connection) {
        super(connection);
    }

    @Override
    public Optional<Deckungsart> findById(int id) {
        return queryOne("SELECT ID, Produkt_FK FROM Deckungsart WHERE ID = ?",
                rs -> new Deckungsart(rs.getInt("ID"), rs.getInt("Produkt_FK")),
                id);
    }
}
