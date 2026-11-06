package fr.td.domaine;

/** Part de responsabilité de l'assuré : 0 %, 50 % ou 100 % (A4). */
public record Responsabilite(int pourcentage) {

    public Responsabilite {
        if (pourcentage != 0 && pourcentage != 50 && pourcentage != 100) {
            throw new IllegalArgumentException(
                    "la responsabilité de l'assuré est de 0 %, 50 % ou 100 %");
        }
    }

    /** H13 : seul 0 % vaut « non responsable ». */
    public boolean estNonResponsable() {
        return pourcentage == 0;
    }

    /** A9 : rien à 100 %, la moitié à 50 %, tout à 0 %. */
    public Montant partNonResponsable(Montant dommages) {
        return switch (pourcentage) {
            case 100 -> Montant.ZERO;
            case 50 -> dommages.moitie();
            default -> dommages;
        };
    }
}
