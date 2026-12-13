package de.htwberlin.dbtech.aufgaben.ue03;

import de.htwberlin.dbtech.aufgaben.ue03.dao.*;
import de.htwberlin.dbtech.aufgaben.ue03.dao.jdbc.*;
import de.htwberlin.dbtech.aufgaben.ue03.model.*;
import de.htwberlin.dbtech.exceptions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;

/**
 * Variante nach dem Data-Mapper-Muster: Der Service enthaelt nur die Fachlogik,
 * SQL steht ausschliesslich in den DAOs.
 */
public class VersicherungServiceDao implements IVersicherungService {
    private static final Logger L = LoggerFactory.getLogger(VersicherungServiceDao.class);

    private VertragDao vertragDao;
    private KundeDao kundeDao;
    private DeckungsartDao deckungsartDao;
    private DeckungsbetragDao deckungsbetragDao;
    private DeckungspreisDao deckungspreisDao;
    private AblehnungsregelDao ablehnungsregelDao;
    private DeckungDao deckungDao;

    @Override
    public void setConnection(Connection connection) {
        vertragDao = new JdbcVertragDao(connection);
        kundeDao = new JdbcKundeDao(connection);
        deckungsartDao = new JdbcDeckungsartDao(connection);
        deckungsbetragDao = new JdbcDeckungsbetragDao(connection);
        deckungspreisDao = new JdbcDeckungspreisDao(connection);
        ablehnungsregelDao = new JdbcAblehnungsregelDao(connection);
        deckungDao = new JdbcDeckungDao(connection);
    }

    @Override
    public void createDeckung(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag) {
        L.info("vertragsId: " + vertragsId);
        L.info("deckungsartId: " + deckungsartId);
        L.info("deckungsbetrag: " + deckungsbetrag);
        if (vertragDao == null) {
            throw new DataException("Connection not set");
        }

        Vertrag vertrag = vertragDao.findById(vertragsId)
                .orElseThrow(() -> new VertragExistiertNichtException(vertragsId));
        Deckungsart deckungsart = deckungsartDao.findById(deckungsartId)
                .orElseThrow(() -> new DeckungsartExistiertNichtException(deckungsartId));
        if (deckungsart.produktId() != vertrag.produktId()) {
            throw new DeckungsartPasstNichtZuProduktException(deckungsart.produktId(), vertrag.produktId());
        }
        int deckungsbetragId = deckungsbetragDao.findId(deckungsartId, deckungsbetrag)
                .orElseThrow(() -> new UngueltigerDeckungsbetragException(deckungsbetrag));
        if (!deckungspreisDao.existsGueltigAm(deckungsbetragId, vertrag.versicherungsbeginn())) {
            throw new DeckungspreisNichtVorhandenException(deckungsbetrag);
        }
        pruefeAblehnungsregeln(vertrag, deckungsartId, deckungsbetrag);

        deckungDao.insert(new Deckung(vertragsId, deckungsartId, deckungsbetrag));
        L.info("ende");
    }

    private void pruefeAblehnungsregeln(Vertrag vertrag, int deckungsartId, BigDecimal deckungsbetrag) {
        var regeln = ablehnungsregelDao.findByDeckungsart(deckungsartId);
        if (regeln.isEmpty()) {
            return;
        }
        Kunde kunde = kundeDao.findById(vertrag.kundeId())
                .filter(k -> k.geburtsdatum() != null)
                .orElseThrow(() -> new DataException("Geburtsdatum des Kunden fehlt"));
        int alter = kunde.alterAm(vertrag.versicherungsbeginn());
        if (regeln.stream().anyMatch(r -> r.trifftZu(deckungsbetrag, alter))) {
            throw new DeckungsartNichtRegelkonformException(deckungsartId);
        }
    }
}
