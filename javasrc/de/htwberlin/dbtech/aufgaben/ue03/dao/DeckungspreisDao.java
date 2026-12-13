package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.time.LocalDate;

public interface DeckungspreisDao {
    boolean existsGueltigAm(int deckungsbetragId, LocalDate stichtag);
}
