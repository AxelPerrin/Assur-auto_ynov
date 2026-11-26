package fr.td.indemnisation;

/** Garantie du contrat (A1), dans le langage de l'Indemnisation. */
public enum Garantie {
    TIERS, VOL, BRIS_DE_GLACE, TOUS_RISQUES;

    /** Traduit la garantie reçue du contexte Déclaration. */
    public static Garantie depuis(fr.td.declaration.Garantie garantie) {
        return valueOf(garantie.name());
    }

    /** Traduit la garantie pour la question posée au contexte Barèmes. */
    public fr.td.baremes.Garantie versBaremes() {
        return fr.td.baremes.Garantie.valueOf(name());
    }
}
