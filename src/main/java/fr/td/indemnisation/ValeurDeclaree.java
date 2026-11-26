package fr.td.indemnisation;


import java.util.Objects;

/** Valeur donnée à la souscription : jamais un plafond pour A8. */
public record ValeurDeclaree(Montant montant) {

    public ValeurDeclaree {
        Objects.requireNonNull(montant);
    }

    public boolean superieurA(Montant autre) {
        return montant.superieurA(autre);
    }
}
