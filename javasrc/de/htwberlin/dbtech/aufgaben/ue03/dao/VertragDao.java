package de.htwberlin.dbtech.aufgaben.ue03.dao;

import de.htwberlin.dbtech.aufgaben.ue03.model.Vertrag;

import java.util.Optional;

public interface VertragDao {
    Optional<Vertrag> findById(int id);
}
