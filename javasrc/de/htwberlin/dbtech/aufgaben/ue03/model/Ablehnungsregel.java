package de.htwberlin.dbtech.aufgaben.ue03.model;

import java.math.BigDecimal;

public record Ablehnungsregel(String regelBetrag, String regelAlter) {

    /** Die Regel trifft zu, wenn beide Bestandteile true liefern. */
    public boolean trifftZu(BigDecimal deckungsbetrag, int alter) {
        return pruefe(deckungsbetrag, regelBetrag) && pruefe(BigDecimal.valueOf(alter), regelAlter);
    }

    private static boolean pruefe(BigDecimal wert, String regel) {
        String[] teile = regel.trim().split("\\s+");
        if (teile.length != 2) {
            throw new IllegalArgumentException("Ungueltige Regel: " + regel);
        }
        String relOp = teile[0];
        if (relOp.equals("-")) {
            return true;
        }
        int vergleich = wert.compareTo(new BigDecimal(teile[1]));
        return switch (relOp) {
            case "=" -> vergleich == 0;
            case "!=" -> vergleich != 0;
            case "<" -> vergleich < 0;
            case "<=" -> vergleich <= 0;
            case ">" -> vergleich > 0;
            case ">=" -> vergleich >= 0;
            default -> throw new IllegalArgumentException(relOp);
        };
    }
}
