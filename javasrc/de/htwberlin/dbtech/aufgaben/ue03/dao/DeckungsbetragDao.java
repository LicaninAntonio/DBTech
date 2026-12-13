package de.htwberlin.dbtech.aufgaben.ue03.dao;

import java.math.BigDecimal;
import java.util.Optional;

public interface DeckungsbetragDao {
    Optional<Integer> findId(int deckungsartId, BigDecimal deckungsbetrag);
}
