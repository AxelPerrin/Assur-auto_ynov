package fr.td.indemnisation;


import java.util.Objects;

/** Personne couverte par le contrat, copiée depuis ContratPlus. */
public record Assure(Nom nom) {

    public Assure {
        Objects.requireNonNull(nom);
    }
}
