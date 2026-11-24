package fr.td.indemnisation;


import java.util.Objects;

/** Estimation faite avant toute facture : décide de l'expertise (A7). */
public record DommagesEstimes(Montant montant) {

    private static final Montant SEUIL_EXPERTISE = new Montant(1500);

    public DommagesEstimes {
        Objects.requireNonNull(montant);
    }

    public boolean exigeExpertise() {
        return montant.superieurA(SEUIL_EXPERTISE);
    }
}
