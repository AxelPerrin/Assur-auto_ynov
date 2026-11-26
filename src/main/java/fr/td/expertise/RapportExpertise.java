package fr.td.expertise;

import java.util.Objects;

/** Réponse d'Expertis, simulée par une valeur dans les vérifications. */
public record RapportExpertise(ValeurExpert valeur, CoutReparation cout, CodeVei irreparable) {

    public RapportExpertise {
        Objects.requireNonNull(valeur);
        Objects.requireNonNull(cout);
        Objects.requireNonNull(irreparable);
    }

    /** A8 : la règle compare les montants, le code d'Expertis ne décide pas. */
    public boolean estIrreparable() {
        return cout.superieurA(valeur.montant());
    }
}
