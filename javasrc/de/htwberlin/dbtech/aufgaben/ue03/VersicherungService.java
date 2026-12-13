package de.htwberlin.dbtech.aufgaben.ue03;

/*
  @author Ingo Classen
 */

import de.htwberlin.dbtech.exceptions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;

/**
 * VersicherungJdbc
 */
public class VersicherungService implements IVersicherungService {
    private static final Logger L = LoggerFactory.getLogger(VersicherungService.class);
    private Connection connection;

    @Override
    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    private Connection useConnection() {
        if (connection == null) {
            throw new DataException("Connection not set");
        }
        return connection;
    }

    /** Die fuer die Pruefungen benoetigten Daten eines Vertrags. */
    private record VertragsDaten(int produktId, LocalDate versicherungsbeginn, LocalDate geburtsdatum) {
    }

    @Override
    public void createDeckung(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag) {
        L.info("vertragsId: " + vertragsId);
        L.info("deckungsartId: " + deckungsartId);
        L.info("deckungsbetrag: " + deckungsbetrag);

        VertragsDaten vertrag = leseVertrag(vertragsId);
        int produktIdDeckungsart = leseProduktIdDerDeckungsart(deckungsartId);
        if (produktIdDeckungsart != vertrag.produktId()) {
            throw new DeckungsartPasstNichtZuProduktException(produktIdDeckungsart, vertrag.produktId());
        }
        int deckungsbetragId = leseDeckungsbetragId(deckungsartId, deckungsbetrag);
        pruefeDeckungspreis(deckungsbetragId, deckungsbetrag, vertrag.versicherungsbeginn());
        pruefeAblehnungsregeln(deckungsartId, deckungsbetrag, vertrag);
        speichereDeckung(vertragsId, deckungsartId, deckungsbetrag);

        L.info("ende");
    }

    private VertragsDaten leseVertrag(Integer vertragsId) {
        String sql = "SELECT v.Produkt_FK, v.Versicherungsbeginn, k.Geburtsdatum "
                + "FROM Vertrag v JOIN Kunde k ON k.ID = v.Kunde_FK WHERE v.ID = ?";
        try (PreparedStatement ps = useConnection().prepareStatement(sql)) {
            ps.setInt(1, vertragsId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new VertragExistiertNichtException(vertragsId);
                }
                java.sql.Date geburtsdatum = rs.getDate("Geburtsdatum");
                return new VertragsDaten(
                        rs.getInt("Produkt_FK"),
                        rs.getDate("Versicherungsbeginn").toLocalDate(),
                        geburtsdatum == null ? null : geburtsdatum.toLocalDate());
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    private int leseProduktIdDerDeckungsart(Integer deckungsartId) {
        String sql = "SELECT Produkt_FK FROM Deckungsart WHERE ID = ?";
        try (PreparedStatement ps = useConnection().prepareStatement(sql)) {
            ps.setInt(1, deckungsartId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DeckungsartExistiertNichtException(deckungsartId);
                }
                return rs.getInt("Produkt_FK");
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    private int leseDeckungsbetragId(Integer deckungsartId, BigDecimal deckungsbetrag) {
        String sql = "SELECT ID FROM Deckungsbetrag WHERE Deckungsart_FK = ? AND Deckungsbetrag = ?";
        try (PreparedStatement ps = useConnection().prepareStatement(sql)) {
            ps.setInt(1, deckungsartId);
            ps.setBigDecimal(2, deckungsbetrag);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new UngueltigerDeckungsbetragException(deckungsbetrag);
                }
                return rs.getInt("ID");
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    private void pruefeDeckungspreis(int deckungsbetragId, BigDecimal deckungsbetrag, LocalDate stichtag) {
        String sql = "SELECT 1 FROM Deckungspreis "
                + "WHERE Deckungsbetrag_FK = ? AND ? BETWEEN Gueltig_Von AND Gueltig_Bis";
        try (PreparedStatement ps = useConnection().prepareStatement(sql)) {
            ps.setInt(1, deckungsbetragId);
            ps.setDate(2, java.sql.Date.valueOf(stichtag));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DeckungspreisNichtVorhandenException(deckungsbetrag);
                }
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    private void pruefeAblehnungsregeln(Integer deckungsartId, BigDecimal deckungsbetrag, VertragsDaten vertrag) {
        String sql = "SELECT R_Betrag, R_Alter FROM Ablehnungsregel WHERE Deckungsart_FK = ? ORDER BY LfdNr";
        try (PreparedStatement ps = useConnection().prepareStatement(sql)) {
            ps.setInt(1, deckungsartId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (pruefeRegelbestandteil(deckungsbetrag, rs.getString("R_Betrag"))
                            && pruefeRegelbestandteil(alter(vertrag), rs.getString("R_Alter"))) {
                        throw new DeckungsartNichtRegelkonformException(deckungsartId);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    /** Alter des Kunden in vollendeten Jahren bei Versicherungsbeginn. */
    private BigDecimal alter(VertragsDaten vertrag) {
        if (vertrag.geburtsdatum() == null) {
            throw new DataException("Geburtsdatum des Kunden fehlt");
        }
        return BigDecimal.valueOf(Period.between(vertrag.geburtsdatum(), vertrag.versicherungsbeginn()).getYears());
    }

    /**
     * Wertet einen Regelbestandteil wie "&gt;= 200000" aus. Der Operator "-"
     * ("- -" in der Tabelle) bedeutet: keine Einschraenkung.
     */
    private boolean pruefeRegelbestandteil(BigDecimal wert, String regel) {
        String[] teile = regel.trim().split("\\s+");
        if (teile.length != 2) {
            throw new IllegalArgumentException("Ungueltige Regel: " + regel);
        }
        String relOp = teile[0];
        if (relOp.equals("-")) {
            return true;
        }
        int vergleich = wert.compareTo(new BigDecimal(teile[1]));
        return switch (relOp) {
            case "=" -> vergleich == 0;
            case "!=" -> vergleich != 0;
            case "<" -> vergleich < 0;
            case "<=" -> vergleich <= 0;
            case ">" -> vergleich > 0;
            case ">=" -> vergleich >= 0;
            default -> throw new IllegalArgumentException(relOp);
        };
    }

    private void speichereDeckung(Integer vertragsId, Integer deckungsartId, BigDecimal deckungsbetrag) {
        String sql = "INSERT INTO Deckung (Vertrag_FK, Deckungsart_FK, Deckungsbetrag) VALUES (?, ?, ?)";
        try (PreparedStatement ps = useConnection().prepareStatement(sql)) {
            ps.setInt(1, vertragsId);
            ps.setInt(2, deckungsartId);
            ps.setBigDecimal(3, deckungsbetrag);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }
}
