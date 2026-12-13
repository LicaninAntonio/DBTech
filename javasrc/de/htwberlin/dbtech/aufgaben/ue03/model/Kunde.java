package de.htwberlin.dbtech.aufgaben.ue03.model;

import java.time.LocalDate;
import java.time.Period;

public record Kunde(int id, LocalDate geburtsdatum) {

    /** Alter in vollendeten Jahren am Stichtag. */
    public int alterAm(LocalDate stichtag) {
        return Period.between(geburtsdatum, stichtag).getYears();
    }
}
