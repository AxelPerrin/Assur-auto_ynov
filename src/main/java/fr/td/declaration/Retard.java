package fr.td.declaration;

import java.util.Objects;

/** Écart entre la déclaration et son délai : noté, jamais refusé d'office (A2). */
public record Retard(JoursOuvres ecoules, JoursOuvres delai) {

    public Retard {
        Objects.requireNonNull(ecoules);
        Objects.requireNonNull(delai);
    }

    public boolean estConstate() {
        return ecoules.depasse(delai);
    }
}
