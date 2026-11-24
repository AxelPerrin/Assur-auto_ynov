package fr.td.declaration;


import java.util.Objects;

/** Personne qui conduisait lors du sinistre (H3). */
public record Conducteur(Nom nom, Role role) {

    public Conducteur {
        Objects.requireNonNull(nom);
        Objects.requireNonNull(role);
    }
}
