package de.htwberlin.dbtech.aufgaben.ue03.dao.jdbc;

import de.htwberlin.dbtech.aufgaben.ue03.dao.DeckungDao;
import de.htwberlin.dbtech.aufgaben.ue03.model.Deckung;

import java.sql.Connection;

public class JdbcDeckungDao extends AbstractJdbcDao implements DeckungDao {

    public JdbcDeckungDao(Connection connection) {
        super(connection);
    }

    @Override
    public void insert(Deckung deckung) {
        update("INSERT INTO Deckung (Vertrag_FK, Deckungsart_FK, Deckungsbetrag) VALUES (?, ?, ?)",
                deckung.vertragsId(), deckung.deckungsartId(), deckung.deckungsbetrag());
    }
}
