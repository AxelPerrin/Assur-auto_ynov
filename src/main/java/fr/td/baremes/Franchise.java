package fr.td.baremes;


import java.util.Objects;

/** Part retirée de l'indemnité (A5, A6). */
public record Franchise(Montant montant) {

    public static final Franchise AUCUNE = new Franchise(Montant.ZERO);

    public Franchise {
        Objects.requireNonNull(montant);
    }

    public Montant enMontant() {
        return montant;
    }
}
