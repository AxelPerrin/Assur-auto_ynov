package fr.td.indemnisation;

import fr.td.baremes.Agrement;

import java.util.Objects;

/** Garage choisi par l'assuré, réparateur agréé ou non (A5, A16). */
public record Garage(Nom nom, Agrement agree) {

    public Garage {
        Objects.requireNonNull(nom);
        Objects.requireNonNull(agree);
    }

    public boolean estAgree() {
        return agree == Agrement.AGREE;
    }
}
