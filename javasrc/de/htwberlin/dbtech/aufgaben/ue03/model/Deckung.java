package de.htwberlin.dbtech.aufgaben.ue03.model;

import java.math.BigDecimal;

public record Deckung(int vertragsId, int deckungsartId, BigDecimal deckungsbetrag) {
}
