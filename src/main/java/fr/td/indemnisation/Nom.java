package fr.td.indemnisation;

/** Nom d'une personne, d'un garage ou d'un tiers. */
public record Nom(String valeur) {

    public Nom {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("un nom est obligatoire");
        }
    }
}
