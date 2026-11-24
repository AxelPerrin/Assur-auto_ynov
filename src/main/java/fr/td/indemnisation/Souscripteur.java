package fr.td.indemnisation;


import java.util.Objects;

/** Personne qui a signé le contrat et paie la prime, copiée depuis ContratPlus. */
public record Souscripteur(Nom nom) {

    public Souscripteur {
        Objects.requireNonNull(nom);
    }
}
