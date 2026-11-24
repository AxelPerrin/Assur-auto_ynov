package fr.td.expertise;


import java.util.Objects;

/** Valeur du véhicule fixée par l'expert : plafond de l'indemnité (A8). */
public record ValeurExpert(Montant montant) {

    public ValeurExpert {
        Objects.requireNonNull(montant);
    }

    public boolean superieurA(Montant autre) {
        return montant.superieurA(autre);
    }
}
