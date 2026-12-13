package de.htwberlin.dbtech.aufgaben.ue03.dao;

import de.htwberlin.dbtech.aufgaben.ue03.model.Ablehnungsregel;

import java.util.List;

public interface AblehnungsregelDao {
    List<Ablehnungsregel> findByDeckungsart(int deckungsartId);
}
