package fr.td.indemnisation;

/** Coefficient lu dans ContratPlus : seules ses bornes sont gardées. A13 et A14 sont orphelines. */
public record CoefficientBonusMalus(double valeur) {

    public CoefficientBonusMalus {
        if (valeur < 0.50 || valeur > 3.50) {
            throw new IllegalArgumentException(
                    "le coefficient de bonus-malus reste entre 0,50 et 3,50");
        }
    }
}
