package fr.td.declaration;

/** Lieu du sinistre. */
public record Lieu(String valeur) {

    public Lieu {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("le lieu du sinistre est obligatoire");
        }
    }
}
