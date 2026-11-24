package fr.td.declaration;

/** Circonstances du sinistre. */
public record Circonstances(String valeur) {

    public Circonstances {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("les circonstances du sinistre sont obligatoires");
        }
    }
}
