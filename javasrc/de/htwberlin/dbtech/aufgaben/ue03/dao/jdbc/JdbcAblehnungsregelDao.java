package de.htwberlin.dbtech.aufgaben.ue03.dao.jdbc;

import de.htwberlin.dbtech.aufgaben.ue03.dao.AblehnungsregelDao;
import de.htwberlin.dbtech.aufgaben.ue03.model.Ablehnungsregel;

import java.sql.Connection;
import java.util.List;

public class JdbcAblehnungsregelDao extends AbstractJdbcDao implements AblehnungsregelDao {

    public JdbcAblehnungsregelDao(Connection connection) {
        super(connection);
    }

    @Override
    public List<Ablehnungsregel> findByDeckungsart(int deckungsartId) {
        return query("SELECT R_Betrag, R_Alter FROM Ablehnungsregel WHERE Deckungsart_FK = ? ORDER BY LfdNr",
                rs -> new Ablehnungsregel(rs.getString("R_Betrag"), rs.getString("R_Alter")),
                deckungsartId);
    }
}
