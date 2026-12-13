package de.htwberlin.dbtech.aufgaben.ue02;


/*
  @author Ingo Classen
  @author Antonio Licanin
 */

import de.htwberlin.dbtech.exceptions.DataException;
import de.htwberlin.dbtech.exceptions.KundeExistiertNichtException;
import de.htwberlin.dbtech.utils.JdbcUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

/**
 * VersicherungJdbc
 */
public class VersicherungJdbc implements IVersicherungJdbc {
    private static final Logger L = LoggerFactory.getLogger(VersicherungJdbc.class);
    private Connection connection;

    @Override
    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    @SuppressWarnings("unused")
    private Connection useConnection() {
        if (connection == null) {
            throw new DataException("Connection not set");
        }
        return connection;
    }

    @Override
    public List<String> kurzBezProdukte() {
        L.info("start");
        try (Statement statement = connection.createStatement()) {
            ResultSet resultSet = statement.executeQuery("SELECT KurzBez from Produkt");
            while (resultSet.next()) {
                System.out.println(resultSet.getString("KurzBez"));
                System.out.println("\n");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        L.info("ende");
        return null;
    }
    // select KurzBez from Produkt


    @Override
    public Kunde findKundeById(Integer id) {
        L.info("id: " + id);
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM Kunde WHERE ID = ?")) {
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                String name = resultSet.getString("Name");
                LocalDate geburtsdatum = resultSet.getDate("Geburtsdatum").toLocalDate();

                Kunde kunde = new Kunde(id, name, geburtsdatum);

                return kunde;
            }

        } catch (SQLException e) {
            throw new KundeExistiertNichtException(id);
        }
        L.info("ende");
        return null;
    }
    // SELECT * FROM Kunde WHERE ID = ?

    @Override
    public void createVertrag(Integer id, Integer produktId, Integer kundenId, LocalDate versicherungsbeginn) {
        L.info("id: " + id);
        L.info("produktId: " + produktId);
        L.info("kundenId: " + kundenId);
        L.info("versicherungsbeginn: " + versicherungsbeginn);
        L.info("ende");
    }

    @Override
    public BigDecimal calcMonatsrate(Integer vertragsId) {
        L.info("vertragsId: " + vertragsId);

        L.info("ende");
        return null;
    }

}