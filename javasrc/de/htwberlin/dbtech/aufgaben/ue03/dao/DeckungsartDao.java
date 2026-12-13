package de.htwberlin.dbtech.aufgaben.ue03.dao;

import de.htwberlin.dbtech.aufgaben.ue03.model.Deckungsart;

import java.util.Optional;

public interface DeckungsartDao {
    Optional<Deckungsart> findById(int id);
}
