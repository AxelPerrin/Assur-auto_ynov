package fr.td.declaration;


import java.util.Objects;

/** Autre conducteur en cause, dont l'identité est connue (A6). */
public record TiersIdentifie(Nom nom) {

    public TiersIdentifie {
        Objects.requireNonNull(nom);
    }
}
