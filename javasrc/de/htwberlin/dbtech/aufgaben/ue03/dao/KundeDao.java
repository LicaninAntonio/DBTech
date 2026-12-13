package de.htwberlin.dbtech.aufgaben.ue03.dao;

import de.htwberlin.dbtech.aufgaben.ue03.model.Kunde;

import java.util.Optional;

public interface KundeDao {
    Optional<Kunde> findById(int id);
}
