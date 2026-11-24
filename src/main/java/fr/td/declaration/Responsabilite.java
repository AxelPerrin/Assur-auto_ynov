package fr.td.declaration;

/**
 * Part de responsabilité de l'assuré : 0 %, 50 % ou 100 % (A4).
 * Lue sur le constat amiable, ou fixée par le gestionnaire dans l'Indemnisation.
 */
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
}
