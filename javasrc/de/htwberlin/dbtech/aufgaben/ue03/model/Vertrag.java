package de.htwberlin.dbtech.aufgaben.ue03.model;

import java.time.LocalDate;

public record Vertrag(int id, int produktId, int kundeId, LocalDate versicherungsbeginn) {
}
