package fr.td.expertise;


import java.util.Objects;

/** Prix de la réparation, comparé à la valeur expert (A8). */
public record CoutReparation(Montant montant) {

    public CoutReparation {
        Objects.requireNonNull(montant);
    }

    public boolean superieurA(Montant autre) {
        return montant.superieurA(autre);
    }
}
