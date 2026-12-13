package de.htwberlin.dbtech.aufgaben.ue03.dao.jdbc;

import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungsbetragDao;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.Optional;

public class JdbcDeckungsbetragDao extends AbstractJdbcDao implements DeckungsbetragDao {

    public JdbcDeckungsbetragDao(Connection connection) {
        super(connection);
    }

    @Override
    public Optional<Integer> findId(int deckungsartId, BigDecimal deckungsbetrag) {
        return queryOne("SELECT ID FROM Deckungsbetrag WHERE Deckungsart_FK = ? AND Deckungsbetrag = ?",
                rs -> rs.getInt("ID"),
                deckungsartId, deckungsbetrag);
    }
}
