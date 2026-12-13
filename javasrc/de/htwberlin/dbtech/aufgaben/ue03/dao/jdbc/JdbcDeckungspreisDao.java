package de.htwberlin.dbtech.aufgaben.ue03.dao.jdbc;

import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungspreisDao;

import java.sql.Connection;
import java.time.LocalDate;

public class JdbcDeckungspreisDao extends AbstractJdbcDao implements DeckungspreisDao {

    public JdbcDeckungspreisDao(Connection connection) {
        super(connection);
    }

    @Override
    public boolean existsGueltigAm(int deckungsbetragId, LocalDate stichtag) {
        return !query("SELECT ID FROM Deckungspreis "
                        + "WHERE Deckungsbetrag_FK = ? AND ? BETWEEN Gueltig_Von AND Gueltig_Bis",
                rs -> rs.getInt("ID"),
                deckungsbetragId, java.sql.Date.valueOf(stichtag)).isEmpty();
    }
}
